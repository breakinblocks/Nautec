package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.content.biometank.BiomeTankBlockEntity;
import com.breakinblocks.nautec.content.blockentities.GraftingStationBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTFluids;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.fluids.FluidStack;

public final class ExpansionFeatureTests {
    private static final BlockPos MACHINE = new BlockPos(4, 1, 4);

    private ExpansionFeatureTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("grafting_anchor/keeps_the_sample_block", 80, helper -> {
            helper.setBlock(MACHINE, NTBlocks.GRAFTING_STATION.get());
            GraftingStationBlockEntity station = helper.getBlockEntity(MACHINE, GraftingStationBlockEntity.class);
            station.getItemStackHandler().setStackInSlot(GraftingStationBlockEntity.SAMPLE_SLOT, new ItemStack(Items.STONE));
            station.getItemStackHandler().setStackInSlot(GraftingStationBlockEntity.ANCHOR_SLOT, new ItemStack(NTItems.GRAFTING_ANCHOR.get()));
            helper.assertTrue(station.hasAnchor(), "the anchor is fitted");
            for (int graft = 0; graft < 2; graft++) {
                station.getItemStackHandler().setStackInSlot(GraftingStationBlockEntity.DISH_SLOT, new ItemStack(NTItems.PETRI_DISH.get()));
                station.getItemStackHandler().setStackInSlot(GraftingStationBlockEntity.OUTPUT_SLOT, ItemStack.EMPTY);
                station.getFluidTank().setFluid(new FluidStack(NTFluids.SALT_WATER.getStillFluid(), NTConfig.graftingStationSaltWaterUsage));
                BlockPos origin = helper.absolutePos(MACHINE.above());
                for (int tick = 0; tick < NTConfig.graftingStationDuration + 5; tick++) {
                    station.receivePower(NTConfig.graftingStationPowerUsage, Direction.UP, origin);
                    station.receiveNewPurity(3.0F, Direction.UP, origin);
                    station.commonTick();
                }
                helper.assertFalse(station.getItemStackHandler().getStackInSlot(GraftingStationBlockEntity.OUTPUT_SLOT).isEmpty(), "graft made");
                helper.assertValueEqual(1, station.getItemStackHandler().getStackInSlot(GraftingStationBlockEntity.SAMPLE_SLOT).getCount(),
                        "the sample block stays");
            }
            helper.assertFalse(station.getItemStackHandler().isItemValid(GraftingStationBlockEntity.ANCHOR_SLOT, new ItemStack(Items.STONE)),
                    "only the anchor fits its slot");
            helper.succeed();
        });

        r.add("biome_tank/seeds_from_a_tagged_plant_and_keeps_it_when_broken", 60, helper -> {
            helper.setBlock(MACHINE, NTBlocks.BIOME_TANK.get());
            BiomeTankBlockEntity tank = helper.getBlockEntity(MACHINE, BiomeTankBlockEntity.class);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            BlockPos abs = helper.absolutePos(MACHINE);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

            ItemStack dirt = new ItemStack(Items.DIRT, 4);
            ItemInteractionResult refused = helper.getLevel().getBlockState(abs).useItemOn(dirt, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            helper.assertFalse(refused.consumesAction(), "an untagged item does not seed the tank");
            helper.assertTrue(tank.getPlant() == null, "the tank stays unseeded");
            helper.assertValueEqual(4, dirt.getCount(), "the untagged item is not used up");

            ItemStack bamboo = new ItemStack(Items.BAMBOO, 3);
            player.setItemInHand(InteractionHand.MAIN_HAND, bamboo);
            ItemInteractionResult seeded = helper.getLevel().getBlockState(abs).useItemOn(bamboo, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(seeded.consumesAction(), "a tagged plant seeds the tank");
            helper.assertTrue(tank.getPlant() != null && tank.getPlant().value() == Items.BAMBOO, "the tank now grows bamboo");
            helper.assertValueEqual(2, bamboo.getCount(), "seeding uses one plant");

            ItemStack drop = new ItemStack(NTBlocks.BIOME_TANK.get());
            drop.applyComponents(tank.collectComponents());
            helper.assertTrue(drop.has(NTDataComponents.BIOME_TANK_PLANT.get())
                    && drop.get(NTDataComponents.BIOME_TANK_PLANT.get()).value() == Items.BAMBOO, "the dropped tank remembers its plant");
            helper.succeed();
        });
    }

}
