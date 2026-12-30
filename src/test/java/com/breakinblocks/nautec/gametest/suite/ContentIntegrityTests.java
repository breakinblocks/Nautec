package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blocks.BuddingPrismarineBlock;
import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;

public final class ContentIntegrityTests {

    public static void register(NTTestRegistrar r) {
        r.add("content/every_structure_still_parses", 5, helper -> {
            HolderLookup.RegistryLookup<Structure> structures =
                    helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);

            for (String name : List.of("ruins_1", "stone_crystal_geode", "deepslate_crystal_geode", "underwater_gateway")) {
                ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, Nautec.rl(name));
                if (structures.get(key).isEmpty()) {
                    helper.fail("Structure " + name + " did not load. The shared NTJigsawStructure codec must keep the "
                            + "same field names as the three original copies, or existing worlds lose their structures.");
                }
                StructureTemplate template = helper.getLevel().getStructureManager().get(Nautec.rl(name))
                        .orElseThrow(() -> helper.assertionException("Missing structure template " + name));
                StructurePlaceSettings settings = new StructurePlaceSettings();
                List<StructureTemplate.StructureBlockInfo> sources = template.filterBlocks(BlockPos.ZERO, settings, NTBlocks.BUDDING_PRISMARINE.get());
                helper.assertValueEqual(sources.size(), name.equals("ruins_1") ? 1 : 0, "Budding Prismarine count in " + name);
                for (StructureTemplate.StructureBlockInfo source : sources) {
                    helper.assertTrue(template.filterBlocks(BlockPos.ZERO, settings, Blocks.WATER).stream()
                                    .anyMatch(water -> water.pos().distManhattan(source.pos()) == 1
                                            && BuddingPrismarineBlock.canClusterGrowAtState(water.state())),
                            "Budding Prismarine in " + name + " needs an exposed face for growth");
                }
            }

            HolderLookup.RegistryLookup<StructureTemplatePool> pools =
                    helper.getLevel().registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
            if (pools.get(ResourceKey.create(Registries.TEMPLATE_POOL, Nautec.rl("underwater_gateway"))).isEmpty()) {
                helper.fail("The underwater gateway template pool did not load");
            }
            helper.succeed();
        });

        r.add("content/every_particle_has_a_definition", 5, helper -> {
            List<String> missing = new ArrayList<>();
            for (ParticleType<?> particle : BuiltInRegistries.PARTICLE_TYPE) {
                ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(particle);
                if (id == null || !id.getNamespace().equals(Nautec.MODID)) continue;

                String definition = "/assets/" + id.getNamespace() + "/particles/" + id.getPath() + ".json";
                String texture = "/assets/" + id.getNamespace() + "/textures/particle/" + id.getPath() + ".png";
                if (ContentIntegrityTests.class.getResource(definition) == null) {
                    missing.add(definition);
                }
                if (ContentIntegrityTests.class.getResource(texture) == null) {
                    missing.add(texture);
                }
            }
            if (!missing.isEmpty()) {
                helper.fail("Particles crash the client without these files: " + String.join(", ", missing));
            }
            helper.succeed();
        });
    }

    private ContentIntegrityTests() {
    }
}
