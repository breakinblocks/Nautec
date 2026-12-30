package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import com.breakinblocks.nautec.api.multiblocks.Multiblock;
import com.breakinblocks.nautec.content.blockentities.multiblock.controller.DrainBlockEntity;
import com.breakinblocks.nautec.content.extradimensional.ExtradimensionalFrameBlock;
import com.breakinblocks.nautec.content.extradimensional.FramePart;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;

public final class IssueTrackerTests {
    private static final BlockPos POS = new BlockPos(4, 3, 4);

    private IssueTrackerTests() {
    }

    private static void breakAs(GameTestHelper helper, Player player, BlockPos relative) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        ItemStack tool = player.getMainHandItem().copy();
        BlockState adjusted = state.getBlock().playerWillDestroy(level, pos, state, player);
        boolean canHarvest = !player.preventsBlockDrops() && adjusted.canHarvestBlock(level, pos, player);
        boolean removed = adjusted.onDestroyedByPlayer(level, pos, player, tool, canHarvest, level.getFluidState(pos));
        if (removed) {
            adjusted.getBlock().destroy(level, pos, adjusted);
        }
        if (removed && canHarvest) {
            adjusted.getBlock().playerDestroy(level, (ServerPlayer) player, pos, adjusted, blockEntity, tool);
        }
    }

    private static int analyzerDrops(GameTestHelper helper, BlockPos relative) {
        int count = 0;
        for (ItemEntity drop : helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(relative)).inflate(3))) {
            helper.assertTrue(drop.getItem().is(NTBlocks.BACTERIAL_ANALYZER.asItem()), "unexpected drop " + drop.getItem());
            count += drop.getItem().getCount();
        }
        return count;
    }

    public static void register(NTTestRegistrar r) {
        r.add("issues/breaking_the_analyzer_microscope_drops_the_analyzer", 20, helper -> {
            BlockPos base = new BlockPos(4, 2, 4);
            helper.setBlock(base, NTBlocks.BACTERIAL_ANALYZER.get());
            helper.assertBlockPresent(NTBlocks.BACTERIAL_ANALYZER_TOP.get(), base.above());
            Player player = helper.makeMockServerPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
            breakAs(helper, player, base.above());
            helper.assertBlockNotPresent(NTBlocks.BACTERIAL_ANALYZER_TOP.get(), base.above());
            helper.assertBlockNotPresent(NTBlocks.BACTERIAL_ANALYZER.get(), base);
            helper.assertValueEqual(analyzerDrops(helper, base), 1, "Bacterial Analyzers dropped");
            helper.succeed();
        });

        r.add("issues/containment_frames_resist_flowing_water", 80, helper -> {
            var frames = new ExtradimensionalFrameBlock[]{NTBlocks.RIFT_CONTAINMENT_FRAME.get(),
                    NTBlocks.VOID_CONTAINMENT_FRAME.get(), NTBlocks.ABYSSAL_CONTAINMENT_FRAME.get(),
                    NTBlocks.EVENT_HORIZON_CONTAINMENT_FRAME.get()};
            for (int i = 0; i < frames.length; i++) {
                BlockPos pos = new BlockPos(1 + i * 2, 2, 4);
                for (FramePart part : FramePart.values()) {
                    helper.assertFalse(frames[i].defaultBlockState().setValue(ExtradimensionalFrameBlock.PART, part).is(BlockTags.WASHED_AWAY_BY_FLUIDS),
                            "Water must not replace " + frames[i] + " in state " + part);
                }
                helper.setBlock(pos, frames[i]);
                helper.setBlock(pos.above(), Blocks.WATER);
            }
            helper.runAfterDelay(30, () -> {
                for (int i = 0; i < frames.length; i++) {
                    helper.assertTrue(helper.getBlockState(new BlockPos(1 + i * 2, 2, 4)).is(frames[i]),
                            "Flowing water destroyed a containment frame");
                }
                helper.succeed();
            });
        });
        r.add("issues/drain_empty_tank_ignores_filled_bucket", 20, helper -> {
            helper.setBlock(POS, NTBlocks.DRAIN.get().defaultBlockState().setValue(Multiblock.FORMED, true));
            DrainBlockEntity drain = helper.getBlockEntity(POS, DrainBlockEntity.class);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
            BlockPos abs = helper.absolutePos(POS);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
            helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit);
            helper.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "Filled bucket remains intact");
            helper.assertTrue(drain.getFluidTank().getFluid().isEmpty(), "Empty drain stays empty");
            drain.getFluidTank().fill(new FluidStack(Fluids.WATER, 2000));
            helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit);
            helper.assertValueEqual(2000, drain.getFluidTank().getFluidAmount(), "A full bucket takes no fluid");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit);
            helper.assertValueEqual(1000, drain.getFluidTank().getFluidAmount(), "An empty bucket takes one bucket");
            helper.succeed();
        });
    }
}
