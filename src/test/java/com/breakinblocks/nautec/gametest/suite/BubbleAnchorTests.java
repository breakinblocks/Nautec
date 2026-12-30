package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.content.bubble.AirPocketBlockEntity;
import com.breakinblocks.nautec.content.bubble.BubbleAnchorBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class BubbleAnchorTests {
    private static final BlockPos ANCHOR = new BlockPos(4, 4, 4);
    private static final int RADIUS = 2;

    private BubbleAnchorTests() {
    }

    private static void flood(GameTestHelper helper) {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    BlockPos pos = ANCHOR.offset(dx, dy, dz);
                    if (!pos.equals(ANCHOR)) {
                        helper.setBlock(pos, Blocks.WATER.defaultBlockState());
                    }
                }
            }
        }
    }

    private static int countIn(GameTestHelper helper, Block block) {
        int count = 0;
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    if (helper.getBlockState(ANCHOR.offset(dx, dy, dz)).is(block)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private static BubbleAnchorBlockEntity anchor(GameTestHelper helper) {
        helper.setBlock(ANCHOR, NTBlocks.BUBBLE_ANCHOR.get());
        BubbleAnchorBlockEntity anchor = helper.getBlockEntity(ANCHOR, BubbleAnchorBlockEntity.class);
        anchor.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.DRIED_KELP_BLOCK, 4));
        return anchor;
    }

    private static void ticks(BubbleAnchorBlockEntity anchor, int count) {
        for (int i = 0; i < count; i++) {
            anchor.commonTick();
        }
    }

    private interface Body {
        void run();
    }

    private static void withSmallField(Body body) {
        int radius = NTConfig.bubbleAnchorRadius;
        int max = NTConfig.bubbleAnchorMaxRadius;
        try {
            NTConfig.bubbleAnchorRadius = RADIUS;
            NTConfig.bubbleAnchorMaxRadius = RADIUS + 1;
            body.run();
        } finally {
            NTConfig.bubbleAnchorRadius = radius;
            NTConfig.bubbleAnchorMaxRadius = max;
        }
    }

    public static void register(NTTestRegistrar r) {
        r.add("bubble_capsule/anchor_release_skips_a_live_pocket", 20, helper -> withSmallField(() -> {
            flood(helper);
            BubbleAnchorBlockEntity anchor = anchor(helper);
            ticks(anchor, 3);
            BlockPos center = ANCHOR.offset(1, 1, 1);
            helper.setBlock(center, NTBlocks.AIR_POCKET.get());
            helper.getBlockEntity(center, AirPocketBlockEntity.class).start(helper.getLevel(), 1, 600);
            anchor.setEnabled(false);
            ticks(anchor, 3);
            helper.assertTrue(helper.getBlockState(ANCHOR.offset(2, 2, 2)).is(NTBlocks.HELD_WATER.get()), "the pocket keeps its water held");
            helper.assertTrue(helper.getBlockState(ANCHOR.offset(-2, -2, -2)).is(Blocks.WATER), "the rest of the field refills");
            helper.setBlock(center, Blocks.STONE.defaultBlockState());
            helper.assertTrue(helper.getBlockState(ANCHOR.offset(2, 2, 2)).is(Blocks.WATER), "replacing the core lets the water back");
            helper.succeed();
        }));

        r.add("bubble_anchor/breaking_it_releases_the_water", 20, helper -> withSmallField(() -> {
            flood(helper);
            BubbleAnchorBlockEntity anchor = anchor(helper);
            ticks(anchor, 3);
            helper.assertTrue(countIn(helper, NTBlocks.HELD_WATER.get()) > 0, "water is held");
            helper.getLevel().destroyBlock(helper.absolutePos(ANCHOR), false);
            helper.assertValueEqual(countIn(helper, NTBlocks.HELD_WATER.get()), 0, "breaking the anchor releases everything");
            helper.assertTrue(helper.getBlockState(ANCHOR.above()).is(Blocks.WATER), "the water comes back");
            helper.succeed();
        }));
    }
}
