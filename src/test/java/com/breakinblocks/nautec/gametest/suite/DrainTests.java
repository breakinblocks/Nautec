package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTMultiblocks;
import com.breakinblocks.nautec.utils.MultiblockHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public final class DrainTests {
    private static final BlockPos DRAIN_C = new BlockPos(4, 2, 4);

    private DrainTests() {
    }

    private static void buildFormedDrain(GameTestHelper helper, boolean water) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block block = (dx == 0 && dz == 0) ? NTBlocks.DRAIN.get() : NTBlocks.DRAIN_WALL.get();
                helper.setBlock(DRAIN_C.offset(dx, 0, dz), block);
            }
        }
        helper.assertTrue(MultiblockHelper.form(NTMultiblocks.DRAIN.get(), helper.absolutePos(DRAIN_C), helper.getLevel()), "drain should form");
        if (water) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    helper.setBlock(DRAIN_C.offset(dx, 1, dz), Blocks.WATER);
                }
            }
        }
    }

    public static void register(NTTestRegistrar r) {
        r.add("drain/breaking_a_formed_wall_drops_the_wall", 20, helper -> {
            buildFormedDrain(helper, false);
            BlockPos corner = DRAIN_C.offset(1, 0, 1);
            helper.assertTrue(helper.getBlockState(corner).is(NTBlocks.DRAIN_PART.get()), "the wall is a formed part before breaking");
            helper.getLevel().destroyBlock(helper.absolutePos(corner), true);
            int walls = 0;
            int other = 0;
            for (ItemEntity drop : helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(DRAIN_C)).inflate(3))) {
                if (drop.getItem().is(NTBlocks.DRAIN_WALL.asItem())) {
                    walls += drop.getItem().getCount();
                } else {
                    other += drop.getItem().getCount();
                }
            }
            helper.assertValueEqual(walls, 1, "Deep Sea Drain Walls dropped");
            helper.assertValueEqual(other, 0, "other items dropped");
            helper.succeed();
        });
    }
}
