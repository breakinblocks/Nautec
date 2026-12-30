package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.api.bacteria.BacteriaInstance;
import com.breakinblocks.nautec.content.blockentities.BacterialEnrichmentCatalystBlockEntity;
import com.breakinblocks.nautec.content.blockentities.multiblock.semi.CrystalPurity;
import com.breakinblocks.nautec.content.blockentities.multiblock.semi.PrismarineCrystalBlockEntity;
import com.breakinblocks.nautec.content.blocks.BacterialEnrichmentCatalystBlock;
import com.breakinblocks.nautec.content.blocks.multiblock.semi.PrismarineCrystalBlock;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.registries.NTBacterias;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.item.ItemStack;

public final class BacterialEnrichmentCatalystTests {
    private static final BlockPos TARGET_CORE = new BlockPos(3, 4, 4);
    private static final BlockPos MACHINE = new BlockPos(4, 1, 4);

    private BacterialEnrichmentCatalystTests() {
    }

    private static PrismarineCrystalBlockEntity crystal(GameTestHelper helper, BlockPos core, boolean cultivated, float purity) {
        PrismarineCrystalBlock.build(helper.getLevel(), helper.absolutePos(core), cultivated);
        PrismarineCrystalBlockEntity crystal = helper.getBlockEntity(core, PrismarineCrystalBlockEntity.class);
        crystal.setCrystalPurity(purity);
        return crystal;
    }

    private static BacterialEnrichmentCatalystBlockEntity machine(GameTestHelper helper, BlockPos pos, Direction facing) {
        helper.setBlock(pos, NTBlocks.BACTERIAL_ENRICHMENT_CATALYST.get().defaultBlockState()
                .setValue(BacterialEnrichmentCatalystBlock.FACING, facing));
        return helper.getBlockEntity(pos, BacterialEnrichmentCatalystBlockEntity.class);
    }

    private static BacterialEnrichmentCatalystBlockEntity machine(GameTestHelper helper) {
        return machine(helper, MACHINE, Direction.EAST);
    }

    private static BacteriaInstance colony(GameTestHelper helper, long size, boolean maxed) {
        BacteriaInstance colony = maxed
                ? BacteriaInstance.withMaxStats(NTBacterias.PRISMATOPHILES, helper.getLevel().registryAccess())
                : BacteriaInstance.roll(NTBacterias.PRISMATOPHILES, helper.getLevel().registryAccess());
        colony.setSize(size);
        return colony;
    }

    private static void load(GameTestHelper helper, BacterialEnrichmentCatalystBlockEntity machine, long size) {
        machine.getBacteriaStorage().setBacteria(0, colony(helper, size, false));
    }

    private static void feed(BacterialEnrichmentCatalystBlockEntity machine, int power, float purity) {
        machine.setPowerPerSide(Direction.DOWN, power);
        machine.setPurityPerSide(Direction.DOWN, purity);
        machine.commonTick();
    }

    private static void near(GameTestHelper helper, double actual, double expected, double tolerance, String what) {
        helper.assertTrue(Math.abs(actual - expected) <= tolerance, what + ": expected " + expected + ", got " + actual);
    }

    public static void register(NTTestRegistrar r) {
        r.add("enrichment/state_survives_reload", 20, h -> {
            crystal(h, TARGET_CORE, true, 6f);
            BacterialEnrichmentCatalystBlockEntity machine = machine(h);
            load(h, machine, 4_321);
            machine.setTargetPurity(8.5f);
            feed(machine, 1_234, 6f);
            CompoundTag tag = machine.saveWithoutMetadata(h.getLevel().registryAccess());
            BacterialEnrichmentCatalystBlockEntity copy = new BacterialEnrichmentCatalystBlockEntity(machine.getBlockPos(), machine.getBlockState());
            copy.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), tag));
            h.assertValueEqual(copy.getProgress(), 1_234L, "progress");
            near(h, copy.getTargetPurity(), 8.5f, 0.0001, "target");
            h.assertValueEqual(copy.getBacteriaStorage().getBacteria(0).getSize(), 4_321L, "colony");
            h.succeed();
        });
        r.add("crystal/purity_clamps_to_twelve", 20, h -> {
            PrismarineCrystalBlockEntity crystal = crystal(h, TARGET_CORE, true, 13f);
            near(h, crystal.getCrystalPurity(), CrystalPurity.MAX, 0.0001, "clamped to the cap");
            crystal.setCrystalPurity(9.5f);
            CompoundTag tag = crystal.saveWithoutMetadata(h.getLevel().registryAccess());
            PrismarineCrystalBlockEntity copy = new PrismarineCrystalBlockEntity(crystal.getBlockPos(), crystal.getBlockState());
            copy.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), tag));
            near(h, copy.getCrystalPurity(), 9.5f, 0.0001, "purity above 6 survives a save and load");
            ItemStack stack = PrismarineCrystalBlock.cultivatedItem();
            stack.set(NTDataComponents.CRYSTAL_PURITY, 9.5f);
            RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, h.getLevel().registryAccess());
            ItemStack parsed = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, stack).getOrThrow()).getOrThrow();
            near(h, parsed.getOrDefault(NTDataComponents.CRYSTAL_PURITY, 0f), 9.5f, 0.0001, "the item keeps purity above 6");
            h.succeed();
        });
    }
}
