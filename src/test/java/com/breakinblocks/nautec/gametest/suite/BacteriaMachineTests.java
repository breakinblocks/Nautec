package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.api.blockentities.LaserBlockEntity;
import com.breakinblocks.nautec.api.bacteria.Bacteria;
import com.breakinblocks.nautec.api.bacteria.BacteriaInstance;
import com.breakinblocks.nautec.content.bacteria.SimpleBacteriaStats;
import com.breakinblocks.nautec.content.bacteria.SimpleCollapsedStats;
import com.breakinblocks.nautec.content.blockentities.BacterialAnalyzerBlockEntity;
import com.breakinblocks.nautec.content.blockentities.BacterialFuelCellBlockEntity;
import com.breakinblocks.nautec.content.blockentities.MutatorBlockEntity;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.components.ComponentBacteriaStorage;
import com.breakinblocks.nautec.registries.NTBacterias;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Set;

public final class BacteriaMachineTests {

    private BacteriaMachineTests() {
    }

    static void placeShieldedSource(GameTestHelper helper, BlockPos pos, Direction... openDirections) {
        helper.setBlock(pos, NTBlocks.CREATIVE_POWER_SOURCE.get().defaultBlockState());
        Set<Direction> open = Set.of(openDirections);
        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN || open.contains(direction)) {
                continue;
            }
            helper.setBlock(pos.relative(direction, 2), Blocks.STONE.defaultBlockState());
        }
    }

    static void feedExact(GameTestHelper helper, BlockPos pos) {
        BlockPos abs = helper.absolutePos(pos);
        helper.onEachTick(() -> {
            if (helper.getLevel().getBlockEntity(abs) instanceof LaserBlockEntity laser) {
                laser.receivePower(laser.getRequiredPower(), Direction.UP, abs.above());
            }
        });
    }

    static SimpleCollapsedStats stats(float growthRate, float mutationResistance, float productionRate, int lifespan) {
        return new SimpleCollapsedStats(SimpleBacteriaStats.EMPTY, growthRate, mutationResistance, productionRate, lifespan, -1);
    }

    static BacteriaInstance colony(ResourceKey<Bacteria> bacteria, long size, SimpleCollapsedStats stats, long age) {
        return new BacteriaInstance(bacteria, size, stats, true, age);
    }

    public static void register(NTTestRegistrar r) {
        r.add("bacteria/mutator_outcome_invariant", 400, helper -> {
            BlockPos mutatorPos = new BlockPos(4, 1, 4);
            BlockPos sourcePos = new BlockPos(4, 4, 4);
            helper.setBlock(mutatorPos, NTBlocks.MUTATOR.get().defaultBlockState());
            placeShieldedSource(helper, sourcePos, Direction.DOWN);

            MutatorBlockEntity mutator = helper.getBlockEntity(mutatorPos, MutatorBlockEntity.class);
            if (mutator == null) {
                helper.fail("Expected MutatorBlockEntity");
                return;
            }
            long startSize = 1000;
            mutator.getBacteriaStorage().setBacteria(0, colony(NTBacterias.LITHOPHILES, startSize, stats(1f, 0f, 1f, 2000), 0));
            mutator.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.BONE_MEAL, 4));

            helper.runAfterDelay(320, () -> {
                BacteriaInstance input = mutator.getBacteriaStorage().getBacteria(0);
                BacteriaInstance output = mutator.getBacteriaStorage().getBacteria(1);

                helper.assertTrue(input.getSize() <= startSize, "A mutation attempt should never grow the input colony");

                if (!output.isEmpty()) {
                    helper.assertValueEqual(NTBacterias.CALCIOPHILES, output.getBacteria(), "converted colony");
                    helper.assertFalse(output.isAnalyzed(), "A converted colony should start unanalyzed");
                    helper.assertTrue(input.isEmpty(), "A successful conversion should consume the whole input colony");
                } else {
                    helper.assertFalse(input.isEmpty(), "A failed attempt should keep the input colony");
                    helper.assertTrue(input.getSize() < startSize, "A failed attempt should shrink the input colony");
                }
                helper.succeed();
            });
        });

        r.add("bacteria/fuel_cell_holds_fuel_without_a_target", 120, helper -> {
            BlockPos cellPos = new BlockPos(4, 1, 4);
            helper.setBlock(cellPos, NTBlocks.BACTERIAL_FUEL_CELL.get().defaultBlockState()
                    .setValue(BlockStateProperties.FACING, Direction.DOWN));

            BacterialFuelCellBlockEntity cell = helper.getBlockEntity(cellPos, BacterialFuelCellBlockEntity.class);
            if (cell == null) {
                helper.fail("Expected BacterialFuelCellBlockEntity");
                return;
            }
            cell.getBacteriaStorage().setBacteria(0, colony(NTBacterias.FERROPHILES, 500, stats(1f, 0f, 2.0f, 2000), 0));

            helper.runAfterDelay(100, () -> {
                helper.assertValueEqual(500L, cell.getBacteriaStorage().getBacteria(0).getSize(),
                        "colony size with nothing to power");
                helper.succeed();
            });
        });

        r.add("bacteria/analyzer_completes_and_resets", 200, helper -> {
            BlockPos analyzerPos = new BlockPos(4, 3, 4);
            BlockPos sourcePos = new BlockPos(4, 1, 4);
            helper.setBlock(analyzerPos, NTBlocks.BACTERIAL_ANALYZER.get().defaultBlockState());
            placeShieldedSource(helper, sourcePos, Direction.UP);

            BacterialAnalyzerBlockEntity analyzer = helper.getBlockEntity(analyzerPos, BacterialAnalyzerBlockEntity.class);
            if (analyzer == null) {
                helper.fail("Expected BacterialAnalyzerBlockEntity");
                return;
            }
            ItemStack dish = new ItemStack(NTItems.PETRI_DISH.get());
            dish.set(NTDataComponents.BACTERIA, new ComponentBacteriaStorage(
                    BacteriaInstance.roll(NTBacterias.LITHOPHILES, helper.getLevel().registryAccess())));
            analyzer.getItemStackHandler().setStackInSlot(0, dish);

            helper.runAfterDelay(150, () -> {
                helper.assertTrue(analyzer.getItemStackHandler().getStackInSlot(0).isEmpty(), "Input slot should be empty");
                ItemStack result = analyzer.getItemStackHandler().getStackInSlot(1);
                helper.assertTrue(result.is(NTItems.PETRI_DISH.get()), "Result slot should hold the petri dish");
                ComponentBacteriaStorage component = result.get(NTDataComponents.BACTERIA);
                helper.assertTrue(component != null, "Result dish lost its bacteria component");
                helper.assertTrue(component.bacteriaInstance().isAnalyzed(), "Result dish should be analyzed");
                helper.assertValueEqual(0, analyzer.getProgress(), "Analyzer progress after completing");
                helper.succeed();
            });
        });
    }

}
