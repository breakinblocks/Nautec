package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.api.bacteria.BacteriaInstance;
import com.breakinblocks.nautec.capabilities.bacteria.BacteriaStorage;
import com.breakinblocks.nautec.content.bacteria.SimpleCollapsedStats;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.components.ComponentBacteriaStorage;
import com.breakinblocks.nautec.registries.NTBacterias;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

public final class RecipeAndBacteriaTests {
    private RecipeAndBacteriaTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("bacteria/storage_value_io_roundtrip", 40, helper -> helper.runAfterDelay(1, () -> {
            BacteriaInstance instance = BacteriaInstance.withMaxStats(NTBacterias.HALOBACTERIA, helper.getLevel().registryAccess());
            BacteriaStorage storage = new BacteriaStorage(2);
            storage.setBacteria(0, instance);
            TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
            storage.serialize(out);
            CompoundTag tag = out.buildResult();
            BacteriaStorage loaded = new BacteriaStorage(1);
            loaded.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
            helper.assertValueEqual(2, loaded.getBacteriaSlots(), "loaded slot count");
            BacteriaInstance loadedInstance = loaded.getBacteria(0);
            helper.assertValueEqual(NTBacterias.HALOBACTERIA, loadedInstance.getBacteria(), "loaded bacteria key");
            helper.assertValueEqual(instance.getSize(), loadedInstance.getSize(), "loaded size");
            helper.assertTrue(loadedInstance.isAnalyzed(), "analyzed flag lost");
            assertSameStats(helper, instance, loadedInstance);
            helper.assertTrue(loaded.getBacteria(1).isEmpty(), "loaded slot 1 not empty");
            helper.succeed();
        }));

        r.add("bacteria/instance_codec_roundtrip", 40, helper -> helper.runAfterDelay(1, () -> {
            RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, helper.getLevel().registryAccess());
            BacteriaInstance original = BacteriaInstance.withMaxStats(NTBacterias.CYANOBACTERIA, helper.getLevel().registryAccess());
            Tag encoded = BacteriaInstance.CODEC.encodeStart(ops, original).getOrThrow();
            BacteriaInstance decoded = BacteriaInstance.CODEC.parse(ops, encoded).getOrThrow();
            helper.assertValueEqual(NTBacterias.CYANOBACTERIA, decoded.getBacteria(), "decoded bacteria key");
            helper.assertValueEqual(original.getSize(), decoded.getSize(), "decoded size");
            helper.assertValueEqual(original.isAnalyzed(), decoded.isAnalyzed(), "decoded analyzed flag");
            assertSameStats(helper, original, decoded);
            helper.assertTrue(BacteriaInstance.isSameBacteriaAndStats(original, decoded),
                    "separately decoded instances should compare equal via range equality");
            helper.succeed();
        }));

        r.add("bacteria/instance_age_codec_roundtrip", 40, helper -> helper.runAfterDelay(1, () -> {
            RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, helper.getLevel().registryAccess());
            BacteriaInstance original = BacteriaInstance.withMaxStats(NTBacterias.CYANOBACTERIA, helper.getLevel().registryAccess());
            original.setAge(1234L);
            Tag encoded = BacteriaInstance.CODEC.encodeStart(ops, original).getOrThrow();
            BacteriaInstance decoded = BacteriaInstance.CODEC.parse(ops, encoded).getOrThrow();
            helper.assertValueEqual(1234L, decoded.getAge(), "decoded age");

            helper.assertTrue(encoded instanceof CompoundTag, "encoded instance is not a compound tag");
            CompoundTag legacy = ((CompoundTag) encoded).copy();
            legacy.remove("age");
            BacteriaInstance legacyDecoded = BacteriaInstance.CODEC.parse(ops, legacy).getOrThrow();
            helper.assertValueEqual(0L, legacyDecoded.getAge(), "age of an instance saved before ages existed");
            helper.assertValueEqual(original.getSize(), legacyDecoded.getSize(), "legacy decoded size");
            helper.succeed();
        }));

        r.add("bacteria/petri_dish_component", 40, helper -> helper.runAfterDelay(1, () -> {
            ItemStack dish = new ItemStack(NTItems.PETRI_DISH.get());
            ComponentBacteriaStorage initial = dish.get(NTDataComponents.BACTERIA);
            helper.assertTrue(initial != null, "petri dish has no default bacteria component");
            helper.assertTrue(initial.bacteriaInstance().isEmpty(), "petri dish default bacteria is not empty");
            BacteriaInstance instance = BacteriaInstance.withMaxStats(NTBacterias.HALOBACTERIA, helper.getLevel().registryAccess());
            dish.set(NTDataComponents.BACTERIA, new ComponentBacteriaStorage(instance));
            ComponentBacteriaStorage read = dish.get(NTDataComponents.BACTERIA);
            helper.assertTrue(read != null, "bacteria component missing after set");
            helper.assertValueEqual(NTBacterias.HALOBACTERIA, read.bacteriaInstance().getBacteria(), "component bacteria key");
            helper.assertValueEqual(instance.getSize(), read.bacteriaInstance().getSize(), "component bacteria size");
            helper.assertTrue(read.bacteriaInstance().isAnalyzed(), "component analyzed flag lost");
            helper.succeed();
        }));
    }

    private static void assertSameStats(GameTestHelper helper, BacteriaInstance expected, BacteriaInstance actual) {
        helper.assertTrue(expected.getStats() instanceof SimpleCollapsedStats, "expected stats are not simple stats");
        helper.assertTrue(actual.getStats() instanceof SimpleCollapsedStats, "actual stats are not simple stats");
        SimpleCollapsedStats expectedStats = (SimpleCollapsedStats) expected.getStats();
        SimpleCollapsedStats actualStats = (SimpleCollapsedStats) actual.getStats();
        helper.assertValueEqual(expectedStats.growthRate(), actualStats.growthRate(), "growth rate");
        helper.assertValueEqual(expectedStats.mutationResistance(), actualStats.mutationResistance(), "mutation resistance");
        helper.assertValueEqual(expectedStats.productionRate(), actualStats.productionRate(), "production rate");
        helper.assertValueEqual(expectedStats.lifespan(), actualStats.lifespan(), "lifespan");
        helper.assertValueEqual(expectedStats.color(), actualStats.color(), "color");
    }
}
