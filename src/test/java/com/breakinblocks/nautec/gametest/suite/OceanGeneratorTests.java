package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blockentities.generators.ThermalVentTapBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

public final class OceanGeneratorTests {
    private static final BlockPos TAP = new BlockPos(4, 2, 4);

    private OceanGeneratorTests() {
    }

    private static ThermalVentTapBlockEntity tap(GameTestHelper helper, int hotBlocks) {
        ServerLevel level = helper.getLevel();
        int placed = 0;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos below = helper.absolutePos(TAP).offset(x, -1, z);
                level.setBlock(below, (placed++ < hotBlocks ? Blocks.MAGMA_BLOCK : Blocks.STONE).defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        level.setBlock(helper.absolutePos(TAP), NTBlocks.THERMAL_VENT_TAP.get().defaultBlockState(), Block.UPDATE_ALL);
        ThermalVentTapBlockEntity tap = (ThermalVentTapBlockEntity) level.getBlockEntity(helper.absolutePos(TAP));
        tap.scan(level);
        return tap;
    }

    public static void register(NTTestRegistrar r) {
        r.add("generators/vent_tap_pushes_salt_into_adjacent_inventory", 60, helper -> {
            ThermalVentTapBlockEntity tap = tap(helper, 1);
            BlockPos chestPos = TAP.east();
            helper.setBlock(chestPos, Blocks.CHEST);
            tap.getItemStackHandler().setStackInSlot(0, new ItemStack(NTItems.SALT.get(), 5));
            helper.succeedWhen(() -> {
                ChestBlockEntity chest = helper.getBlockEntity(chestPos, ChestBlockEntity.class);
                int salt = 0;
                for (int i = 0; i < chest.getContainerSize(); i++) {
                    if (chest.getItem(i).is(NTItems.SALT.get())) {
                        salt += chest.getItem(i).getCount();
                    }
                }
                helper.assertValueEqual(salt, 5, "salt in the chest");
                helper.assertTrue(tap.getItemStackHandler().getStackInSlot(0).isEmpty(), "the tap's salt slot is emptied");
            });
        });
    }
}
