package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blockentities.FishingStationBlockEntity;
import com.breakinblocks.nautec.content.blockentities.PressureForgeBlockEntity;
import com.breakinblocks.nautec.content.distributor.DistributorBlockEntity;
import com.breakinblocks.nautec.content.distributor.DistributorLink;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

public final class DistributorTests {
    private static final BlockPos DISTRIBUTOR = new BlockPos(4, 1, 4);
    private static final BlockPos CHEST = new BlockPos(4, 1, 5);

    private DistributorTests() {
    }

    private static DistributorBlockEntity distributor(GameTestHelper helper) {
        helper.setBlock(DISTRIBUTOR, NTBlocks.DISTRIBUTOR.get());
        helper.setBlock(CHEST, Blocks.CHEST.defaultBlockState());
        return helper.getBlockEntity(DISTRIBUTOR, DistributorBlockEntity.class);
    }

    private static Container chest(GameTestHelper helper) {
        return helper.getBlockEntity(CHEST, ChestBlockEntity.class);
    }

    private static int count(Container container, Item item) {
        int total = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (container.getItem(i).is(item)) {
                total += container.getItem(i).getCount();
            }
        }
        return total;
    }

    private static void link(GameTestHelper helper, DistributorBlockEntity distributor, BlockPos relative, Direction face) {
        helper.assertValueEqual(distributor.toggle(helper.absolutePos(relative), face), DistributorBlockEntity.LinkResult.LINKED, "link " + relative);
    }

    public static void register(NTTestRegistrar r) {
        r.add("distributor/collects_outputs_into_a_neighbour", 20, helper -> {
            DistributorBlockEntity distributor = distributor(helper);
            BlockPos forgePos = new BlockPos(1, 1, 1);
            helper.setBlock(forgePos, NTBlocks.PRESSURE_FORGE.get());
            PressureForgeBlockEntity forge = helper.getBlockEntity(forgePos, PressureForgeBlockEntity.class);
            forge.getItemStackHandler().setStackInSlot(1, new ItemStack(NTItems.DEEP_STEEL_PLATING.get(), 5));
            forge.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 3));
            link(helper, distributor, forgePos, Direction.UP);
            distributor.cycle(helper.getLevel());
            helper.assertValueEqual(count(chest(helper), NTItems.DEEP_STEEL_PLATING.get()), 5, "outputs collected into the chest");
            helper.assertValueEqual(forge.getItemStackHandler().getStackInSlot(0).getCount(), 3, "inputs are never collected");
            helper.succeed();
        });

        r.add("distributor/keeps_ghost_inputs_stocked", 20, helper -> {
            DistributorBlockEntity distributor = distributor(helper);
            BlockPos forgePos = new BlockPos(1, 1, 1);
            helper.setBlock(forgePos, NTBlocks.PRESSURE_FORGE.get());
            PressureForgeBlockEntity forge = helper.getBlockEntity(forgePos, PressureForgeBlockEntity.class);
            helper.assertTrue(forge.setGhost(0, new ItemStack(NTItems.AQUARINE_STEEL_INGOT.get())), "an input slot takes a ghost");
            chest(helper).setItem(0, new ItemStack(NTItems.AQUARINE_STEEL_INGOT.get(), 40));
            chest(helper).setItem(1, new ItemStack(Items.DIRT, 10));
            link(helper, distributor, forgePos, Direction.NORTH);
            distributor.cycle(helper.getLevel());
            helper.assertValueEqual(forge.getItemStackHandler().getStackInSlot(0).getCount(), 40, "the ghost slot fills from the chest");
            helper.assertValueEqual(count(chest(helper), Items.DIRT), 10, "nothing else is taken");
            helper.succeed();
        });

        r.add("distributor/feeds_one_machine_from_another", 20, helper -> {
            DistributorBlockEntity distributor = distributor(helper);
            BlockPos fishingPos = new BlockPos(1, 1, 1);
            BlockPos forgePos = new BlockPos(7, 1, 1);
            helper.setBlock(fishingPos, NTBlocks.FISHING_STATION.get());
            helper.setBlock(forgePos, NTBlocks.PRESSURE_FORGE.get());
            FishingStationBlockEntity fishing = helper.getBlockEntity(fishingPos, FishingStationBlockEntity.class);
            PressureForgeBlockEntity forge = helper.getBlockEntity(forgePos, PressureForgeBlockEntity.class);
            fishing.getItemStackHandler().setStackInSlot(3, new ItemStack(Items.COD, 12));
            forge.setGhost(0, new ItemStack(Items.COD));
            link(helper, distributor, fishingPos, Direction.UP);
            link(helper, distributor, forgePos, Direction.UP);
            distributor.cycle(helper.getLevel());
            helper.assertValueEqual(forge.getItemStackHandler().getStackInSlot(0).getCount(), 12, "one machine's output feeds another's ghost input");
            helper.assertValueEqual(count(chest(helper), Items.COD), 0, "nothing was left over to export");
            helper.succeed();
        });

        r.add("distributor/requests_stock_any_block_without_churn", 20, helper -> {
            DistributorBlockEntity distributor = distributor(helper);
            BlockPos barrelPos = new BlockPos(1, 1, 1);
            helper.setBlock(barrelPos, Blocks.BARREL.defaultBlockState());
            chest(helper).setItem(0, new ItemStack(Items.COBBLESTONE, 64));
            link(helper, distributor, barrelPos, Direction.UP);
            DistributorLink link = distributor.link(0);
            link.setItem(0, new ItemStack(Items.COBBLESTONE, 16));
            distributor.cycle(helper.getLevel());
            distributor.cycle(helper.getLevel());
            BarrelBlockEntity barrel = helper.getBlockEntity(barrelPos, BarrelBlockEntity.class);
            helper.assertValueEqual(count(barrel, Items.COBBLESTONE), 16, "the barrel is kept at its requested amount");
            helper.assertValueEqual(count(chest(helper), Items.COBBLESTONE), 48, "the rest stays in the chest");
            barrel.setItem(5, new ItemStack(Items.FLINT, 3));
            distributor.cycle(helper.getLevel());
            helper.assertValueEqual(count(chest(helper), Items.FLINT), 3, "anything else the block holds is collected");
            helper.assertValueEqual(count(barrel, Items.COBBLESTONE), 16, "the requested stock is not collected back out");
            helper.succeed();
        });
    }
}
