package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.api.bacteria.Bacteria;
import com.breakinblocks.nautec.api.bacteria.BacteriaInstance;
import com.breakinblocks.nautec.capabilities.NTCapabilities;
import com.breakinblocks.nautec.capabilities.bacteria.IBacteriaStorage;
import com.breakinblocks.nautec.content.bacteria.SimpleBacteriaStats;
import com.breakinblocks.nautec.content.bacteria.SimpleCollapsedStats;
import com.breakinblocks.nautec.content.blockentities.multiblock.controller.BioReactorBlockEntity;
import com.breakinblocks.nautec.content.items.GraftingToolItem;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.components.ComponentBacteriaStorage;
import com.breakinblocks.nautec.registries.NTBacterias;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import com.breakinblocks.nautec.utils.BacteriaHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

public final class BiologyFixTests {

    private BiologyFixTests() {
    }

    private static void placeShieldedSource(GameTestHelper helper, BlockPos pos, Direction... openDirections) {
        helper.setBlock(pos, NTBlocks.CREATIVE_POWER_SOURCE.get().defaultBlockState());
        Set<Direction> open = Set.of(openDirections);
        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN || open.contains(direction)) {
                continue;
            }
            helper.setBlock(pos.relative(direction, 2), Blocks.STONE.defaultBlockState());
        }
    }

    private static SimpleCollapsedStats stats(float growthRate, float mutationResistance, float productionRate, int lifespan) {
        return new SimpleCollapsedStats(SimpleBacteriaStats.EMPTY, growthRate, mutationResistance, productionRate, lifespan, -1);
    }

    private static BacteriaInstance colony(ResourceKey<Bacteria> bacteria, long size, SimpleCollapsedStats stats, long age) {
        return new BacteriaInstance(bacteria, size, stats, true, age);
    }

    private static Item productOf(GameTestHelper helper, ResourceKey<Bacteria> bacteria) {
        Bacteria definition = BacteriaHelper.getBacteria(helper.getLevel().registryAccess(), bacteria);
        if (definition == null) {
            throw helper.assertionException("No bacteria definition for " + bacteria.identifier());
        }
        Item item = definition.resource().resolve();
        if (item == null || item == Items.AIR) {
            throw helper.assertionException("Bacteria " + bacteria.identifier() + " produces nothing");
        }
        return item;
    }

    private static ItemStack fullStack(Item item) {
        ItemStack stack = item.getDefaultInstance();
        stack.setCount(stack.getMaxStackSize());
        return stack;
    }

    public static void register(NTTestRegistrar r) {
        r.add("biology_fix/bio_reactor_pauses_when_output_full", 260, helper -> {
            BlockPos reactorPos = new BlockPos(4, 1, 4);
            BlockPos sourcePos = new BlockPos(4, 1, 6);
            helper.setBlock(reactorPos, NTBlocks.BIO_REACTOR.get().defaultBlockState());
            placeShieldedSource(helper, sourcePos, Direction.NORTH);

            BioReactorBlockEntity reactor = helper.getBlockEntity(reactorPos, BioReactorBlockEntity.class);
            Item product = productOf(helper, NTBacterias.FERROPHILES);
            ItemStack full = fullStack(product);
            int fullCount = full.getCount();

            reactor.getItemStackHandler().setStackInSlot(0, full.copy());
            reactor.getItemStackHandler().setStackInSlot(1, full.copy());
            reactor.getBacteriaStorage().setBacteria(0, colony(NTBacterias.FERROPHILES, NTConfig.bacteriaColonySizeCap,
                    stats(1.0f, 0f, 2.0f, NTConfig.bacteriaLifespanCap), 0));
            reactor.getBacteriaStorage().setBacteria(1, colony(NTBacterias.FERROPHILES, 20,
                    stats(1.0f, 0f, 2.0f, 10), 500));

            long[] pausedAge = new long[1];
            long[] pausedSize = new long[1];
            helper.runAfterDelay(60, () -> {
                helper.assertTrue(reactor.getPower() >= reactor.getRequiredPower(),
                        "Reactor should be powered, had " + reactor.getPower() + " of " + reactor.getRequiredPower());
                pausedAge[0] = reactor.getBacteriaStorage().getBacteria(0).getAge();
                pausedSize[0] = reactor.getBacteriaStorage().getBacteria(1).getSize();
            });

            helper.runAfterDelay(120, () -> {
                helper.assertValueEqual(fullCount, reactor.getItemStackHandler().getStackInSlot(0).getCount(), "full output slot 0 count");
                helper.assertValueEqual(pausedAge[0], reactor.getBacteriaStorage().getBacteria(0).getAge(),
                        "colony age while its output slot is full");
                helper.assertValueEqual(pausedSize[0], reactor.getBacteriaStorage().getBacteria(1).getSize(),
                        "senescent colony size while its output slot is full");
                helper.assertTrue(reactor.getProgress(0) < 100f, "Paused progress should never pass 100, was " + reactor.getProgress(0));
                reactor.getItemStackHandler().setStackInSlot(0, full.copyWithCount(fullCount - 8));
            });

            helper.runAfterDelay(200, () -> {
                helper.assertTrue(reactor.getItemStackHandler().getStackInSlot(0).getCount() > fullCount - 8,
                        "Reactor should resume producing once the output has room");
                helper.assertTrue(reactor.getBacteriaStorage().getBacteria(0).getAge() > pausedAge[0],
                        "Colony should resume aging once the output has room");
                helper.succeed();
            });
        });

        r.add("biology_fix/grafting_keeps_occupied_dish", 40, helper -> helper.runAfterDelay(1, () -> {
            BacteriaInstance existing = colony(NTBacterias.LITHOPHILES, 123, stats(1f, 0f, 1f, 2000), 0);
            BacteriaInstance graft = colony(NTBacterias.CALCIOPHILES, 50, stats(1f, 0f, 1f, 2000), 0);

            ItemStack occupied = new ItemStack(NTItems.PETRI_DISH.get());
            occupied.set(NTDataComponents.BACTERIA, new ComponentBacteriaStorage(existing));
            IBacteriaStorage occupiedStorage = occupied.getCapability(NTCapabilities.BacteriaStorage.ITEM);
            helper.assertTrue(occupiedStorage != null, "Petri dish should expose a bacteria storage");
            helper.assertFalse(GraftingToolItem.canGraftInto(occupiedStorage), "An occupied dish should refuse a graft");
            helper.assertFalse(GraftingToolItem.graftInto(occupiedStorage, graft), "Grafting into an occupied dish should fail");
            BacteriaInstance kept = occupied.get(NTDataComponents.BACTERIA).bacteriaInstance();
            helper.assertValueEqual(NTBacterias.LITHOPHILES, kept.getBacteria(), "colony kept in the occupied dish");
            helper.assertValueEqual(123L, kept.getSize(), "colony size kept in the occupied dish");

            ItemStack empty = new ItemStack(NTItems.PETRI_DISH.get());
            IBacteriaStorage emptyStorage = empty.getCapability(NTCapabilities.BacteriaStorage.ITEM);
            helper.assertTrue(emptyStorage != null, "Empty petri dish should expose a bacteria storage");
            helper.assertTrue(GraftingToolItem.graftInto(emptyStorage, graft), "Grafting into an empty dish should succeed");
            BacteriaInstance grafted = empty.get(NTDataComponents.BACTERIA).bacteriaInstance();
            helper.assertValueEqual(NTBacterias.CALCIOPHILES, grafted.getBacteria(), "colony grafted into the empty dish");
            helper.succeed();
        }));
    }
}
