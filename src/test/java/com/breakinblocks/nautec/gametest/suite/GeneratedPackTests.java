package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.api.bacteria.Bacteria;
import com.breakinblocks.nautec.Nautec;
import net.minecraft.resources.ResourceKey;
import com.breakinblocks.nautec.data.generated.BacteriaJsonWriter;
import com.breakinblocks.nautec.data.generated.GeneratedPackFinder;
import com.breakinblocks.nautec.data.generated.GeneratedPackPaths;
import com.breakinblocks.nautec.data.maps.BacteriaObtainValue;
import com.breakinblocks.nautec.registries.NTBacterias;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.Blocks;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public final class GeneratedPackTests {
    private static final String PROBE = "gametest_probe";
    private static final String BROKEN = "gametest_broken";
    private static final String FOREIGN_KEY = "minecraft:gravel";

    private GeneratedPackTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("generated_pack/obtaining_read_modify_write", 40, helper -> helper.runAfterDelay(1, () -> {
            Path file = GeneratedPackPaths.obtainingFile();
            String backup = readOrNull(file);
            try {
                JsonObject foreign = new JsonObject();
                foreign.add(FOREIGN_KEY, BacteriaJsonWriter.encodeObtaining(
                        new BacteriaObtainValue(NTBacterias.LITHOPHILES, BiomeTags.IS_OCEAN, 0.25f)));
                JsonObject root = new JsonObject();
                root.add("values", foreign);
                BacteriaJsonWriter.writeAtomic(file, BacteriaJsonWriter.pretty(root));

                BacteriaJsonWriter.upsertObtaining(Blocks.DIRT,
                        new BacteriaObtainValue(GeneratedPackPaths.bacteriaKey(PROBE), BiomeTags.IS_OCEAN, 0.5f));
                JsonObject values = BacteriaJsonWriter.readObtaining();
                helper.assertTrue(values.has(FOREIGN_KEY), "upsert dropped a foreign entry");
                helper.assertTrue(values.has("minecraft:dirt"), "upsert did not add the new entry");

                List<String> removed = BacteriaJsonWriter.removeObtainingFor(GeneratedPackPaths.bacteriaId(PROBE));
                helper.assertValueEqual(1, removed.size(), "removed entry count");
                values = BacteriaJsonWriter.readObtaining();
                helper.assertTrue(values.has(FOREIGN_KEY), "remove dropped a foreign entry");
                helper.assertFalse(values.has("minecraft:dirt"), "remove kept the generated entry");

                BacteriaJsonWriter.removeObtainingFor(NTBacterias.LITHOPHILES.identifier());
                helper.assertFalse(Files.exists(file), "The obtaining file should be deleted once it is empty");
                helper.assertTrue(listTempFiles(file.getParent()).isEmpty(), "Atomic writes left .tmp files behind");
            } catch (IOException e) {
                throw helper.assertionException("Obtaining file io failed: " + e.getMessage());
            } finally {
                restore(file, backup);
            }
            helper.succeed();
        }));

        r.add("generated_pack/nigrophiles_load_as_netheritophiles", 40, helper -> helper.runAfterDelay(1, () -> {
            ResourceKey<Bacteria> key = Bacteria.BACTERIA_TYPE_CODEC
                    .parse(JsonOps.INSTANCE, new JsonPrimitive("nautec:nigrophiles"))
                    .getOrThrow();
            helper.assertValueEqual(Nautec.rl("netheritophiles"), key.identifier(), "strain saved under the old name");
            helper.succeed();
        }));

        r.add("generated_pack/quarantine_invalid_json", 40, helper -> helper.runAfterDelay(1, () -> {
            Path broken = GeneratedPackPaths.bacteriaFile(BROKEN);
            Path renamed = GeneratedPackPaths.bacteriaDir().resolve(BROKEN + GeneratedPackPaths.INVALID_SUFFIX);
            try {
                GeneratedPackFinder.scaffold();
                Files.deleteIfExists(renamed);
                BacteriaJsonWriter.writeAtomic(broken, "{ this is not bacteria json }");

                GeneratedPackFinder.quarantineInvalidBacteria();

                helper.assertFalse(Files.exists(broken), "A broken bacteria file should not stay in place");
                helper.assertTrue(Files.isRegularFile(renamed), "A broken bacteria file should be renamed to .json.invalid");
            } catch (IOException e) {
                throw helper.assertionException("Quarantine io failed: " + e.getMessage());
            } finally {
                try {
                    Files.deleteIfExists(broken);
                    Files.deleteIfExists(renamed);
                } catch (IOException ignored) {
                }
            }
            helper.succeed();
        }));
    }

    private static String readOrNull(Path file) {
        try {
            return Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8) : null;
        } catch (IOException e) {
            return null;
        }
    }

    private static void restore(Path file, String backup) {
        try {
            if (backup == null) {
                Files.deleteIfExists(file);
            } else {
                BacteriaJsonWriter.writeAtomic(file, backup);
            }
        } catch (IOException ignored) {
        }
    }

    private static List<Path> listTempFiles(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(path -> path.getFileName().toString().endsWith(".tmp")).toList();
        } catch (IOException e) {
            return List.of();
        }
    }

}
