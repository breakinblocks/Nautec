package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class DataFixTests {
    public static void register(NTTestRegistrar r) {
        r.add("datafix/salvage_and_power_blocks_drop_themselves", 20, 1, helper -> {
            ServerLevel level = helper.getLevel();
            List<Block> blocks = List.of(
                    NTBlocks.BROWN_POLYMER_BLOCK.get(),
                    NTBlocks.CAST_IRON_BLOCK.get(),
                    NTBlocks.ANCHOR.get(),
                    NTBlocks.OIL_BARREL.get(),
                    NTBlocks.CREATIVE_POWER_SOURCE.get(),
                    NTBlocks.CREATIVE_ENERGY_SOURCE.get(),
                    NTBlocks.ENERGY_CONVERTER.get());
            ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
            List<String> problems = new ArrayList<>();

            int x = 1;
            for (Block block : blocks) {
                BlockPos pos = new BlockPos(x, 2, 1);
                x++;
                helper.setBlock(pos, block);
                BlockPos absolute = helper.absolutePos(pos);
                BlockState state = level.getBlockState(absolute);
                BlockEntity blockEntity = level.getBlockEntity(absolute);
                String name = BuiltInRegistries.BLOCK.getKey(block).toString();

                if (state.requiresCorrectToolForDrops() && !pickaxe.isCorrectToolForDrops(state)) {
                    problems.add(name + " needs a tool and an iron pickaxe is not it");
                }
                List<ItemStack> drops = Block.getDrops(state, level, absolute, blockEntity, null, pickaxe);
                if (drops.stream().noneMatch(stack -> stack.is(block.asItem()))) {
                    problems.add(name + " dropped " + drops + " instead of itself");
                }
            }

            if (!problems.isEmpty()) {
                helper.fail(String.join("; ", problems));
                return;
            }
            helper.succeed();
        });
    }

    private DataFixTests() {
    }
}
