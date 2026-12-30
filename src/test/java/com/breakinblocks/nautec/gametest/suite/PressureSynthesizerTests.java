package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityTypes;
import com.breakinblocks.nautec.content.blockentities.PressureForgeBlockEntity;
import com.breakinblocks.nautec.content.blockentities.PressureForgeBlockEntity.Synthesizer;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;

public final class PressureSynthesizerTests {
    private static final BlockPos FORGE = new BlockPos(4, 1, 4);

    private PressureSynthesizerTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("pressure_synthesizer/fit_swap_remove_and_drop", 40, helper -> {
            helper.setBlock(FORGE, NTBlocks.PRESSURE_FORGE.get());
            PressureForgeBlockEntity forge = helper.getBlockEntity(FORGE, PressureForgeBlockEntity.class);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            BlockPos abs = helper.absolutePos(FORGE);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NTItems.PRESSURE_SYNTHESIZER.get()));
            forge.getBlockState().useItemOn(player.getMainHandItem(), helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            helper.assertValueEqual(Synthesizer.BASIC, forge.getSynthesizer(), "fitted synthesizer");
            helper.assertTrue(player.getMainHandItem().isEmpty(), "Fitting should use up the held synthesizer");

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NTItems.ATLANTEAN_PRESSURE_SYNTHESIZER.get()));
            forge.getBlockState().useItemOn(player.getMainHandItem(), helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            helper.assertValueEqual(Synthesizer.ATLANTEAN, forge.getSynthesizer(), "synthesizer after swapping");
            helper.assertTrue(player.getInventory().contains(new ItemStack(NTItems.PRESSURE_SYNTHESIZER.get())), "Swapping should hand back the basic synthesizer");

            player.setShiftKeyDown(true);
            forge.getBlockState().useWithoutItem(helper.getLevel(), player, hit);
            helper.assertValueEqual(Synthesizer.NONE, forge.getSynthesizer(), "synthesizer after removing");
            helper.assertTrue(player.getInventory().contains(new ItemStack(NTItems.ATLANTEAN_PRESSURE_SYNTHESIZER.get())), "Removing should hand back the synthesizer");

            forge.setSynthesizer(Synthesizer.BASIC);
            helper.getLevel().destroyBlock(abs, false);
            helper.runAfterDelay(2, () -> {
                boolean dropped = helper.getEntities(EntityTypes.ITEM, FORGE, 2.0).stream()
                        .anyMatch(item -> item.getItem().is(NTItems.PRESSURE_SYNTHESIZER.get()));
                helper.assertTrue(dropped, "Breaking the forge should drop its synthesizer");
                helper.succeed();
            });
        });
    }
}
