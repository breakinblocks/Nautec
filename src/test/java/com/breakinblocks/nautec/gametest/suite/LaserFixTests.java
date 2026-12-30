package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.server.level.ServerPlayer;
import com.breakinblocks.nautec.content.blockentities.CreativePowerSourceBlockEntity;
import com.breakinblocks.nautec.content.blocks.DecorativePrismarineCrystalPartBlock;
import com.breakinblocks.nautec.content.blocks.multiblock.semi.PrismarineCrystalPartBlock;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public final class LaserFixTests {
    private static final BlockPos SOURCE_POS = new BlockPos(2, 1, 4);

    private LaserFixTests() {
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

    private static CreativePowerSourceBlockEntity source(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos, CreativePowerSourceBlockEntity.class);
    }

    private static ItemEntity floatingItem(GameTestHelper helper, ItemStack stack, double x, double y, double z) {
        Vec3 pos = helper.absoluteVec(new Vec3(x, y, z));
        ItemEntity entity = new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, stack);
        entity.setNoGravity(true);
        entity.setDeltaMovement(Vec3.ZERO);
        helper.getLevel().addFreshEntity(entity);
        return entity;
    }

    private static int countItems(GameTestHelper helper, Item item) {
        int total = 0;
        for (ItemEntity entity : helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds())) {
            if (entity.isAlive() && entity.getItem().is(item)) {
                total += entity.getItem().getCount();
            }
        }
        return total;
    }

    private static Player player(GameTestHelper helper, GameType gameType, ItemStack held) {
        Player player = helper.makeMockServerPlayer(gameType);
        if (gameType == GameType.CREATIVE) {
            player.getAbilities().instabuild = true;
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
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

    private static void placeDecorativeCrystal(GameTestHelper helper, BlockPos bottom) {
        helper.setBlock(bottom, NTBlocks.DECORATIVE_PRISMARINE_CRYSTAL.get().defaultBlockState());
        for (int i = 1; i < 6; i++) {
            helper.setBlock(bottom.above(i), NTBlocks.DECORATIVE_PRISMARINE_CRYSTAL_PART.get().defaultBlockState()
                    .setValue(DecorativePrismarineCrystalPartBlock.INDEX, i));
        }
    }

    private static void assertDecorativeCrystalGone(GameTestHelper helper, BlockPos bottom) {
        for (int i = 0; i < 6; i++) {
            helper.assertBlockPresent(Blocks.AIR, bottom.above(i));
        }
    }

    public static void register(NTTestRegistrar r) {
        registerTransformation(r);
        registerCrystals(r);
    }

    private static void registerTransformation(NTTestRegistrar r) {
        r.add("laserfix/transformation_output_scales_with_result_count", 320, helper -> {
            placeShieldedSource(helper, SOURCE_POS, Direction.EAST);
            helper.setBlock(new BlockPos(6, 1, 4), NTBlocks.MIXER.get().defaultBlockState());
            source(helper, SOURCE_POS).setPurity(2.0f);
            floatingItem(helper, new ItemStack(Items.PRISMARINE_CRYSTALS, 3), 4.5, 1.3, 4.5);

            helper.succeedWhen(() -> {
                helper.assertValueEqual(0, countItems(helper, Items.PRISMARINE_CRYSTALS), "prismarine crystals left in the beam");
                helper.assertValueEqual(6, countItems(helper, NTItems.PRISMARINE_CRYSTAL_SHARD.get()),
                        "three crystals through a recipe yielding two each should make six shards");
            });
        });
    }

    private static void registerCrystals(NTTestRegistrar r) {

        r.add("laserfix/decorative_crystal_part_break_drops_once", 40, helper -> {
            BlockPos bottom = new BlockPos(4, 1, 4);
            placeDecorativeCrystal(helper, bottom);
            Player player = player(helper, GameType.SURVIVAL, ItemStack.EMPTY);

            breakAs(helper, player, bottom.above(3));

            assertDecorativeCrystalGone(helper, bottom);
            helper.assertValueEqual(1, countItems(helper, NTBlocks.DECORATIVE_PRISMARINE_CRYSTAL.asItem()),
                    "breaking an upper part should drop the crystal once");
            helper.succeed();
        });

        r.add("laserfix/decorative_crystal_bottom_break_drops_once", 40, helper -> {
            BlockPos bottom = new BlockPos(4, 1, 4);
            placeDecorativeCrystal(helper, bottom);
            Player player = player(helper, GameType.SURVIVAL, ItemStack.EMPTY);

            breakAs(helper, player, bottom);

            assertDecorativeCrystalGone(helper, bottom);
            helper.assertValueEqual(1, countItems(helper, NTBlocks.DECORATIVE_PRISMARINE_CRYSTAL.asItem()),
                    "breaking the bottom should drop the crystal once");
            helper.succeed();
        });

        r.add("laserfix/prismarine_crystal_space_check_matches_placement", 40, helper -> {
            BlockPos floorClick = new BlockPos(4, 0, 4);
            BlockPos core = new BlockPos(4, 4, 4);
            BlockPos belowCore = core.below();
            BlockPos aboveOldRange = core.above(4);
            ItemStack stack = new ItemStack(NTBlocks.PRISMARINE_CRYSTAL.asItem(), 2);
            Player player = player(helper, GameType.SURVIVAL, stack);

            helper.setBlock(belowCore, Blocks.STONE.defaultBlockState());
            helper.placeAt(player, stack, floorClick, Direction.UP);
            helper.assertBlockPresent(Blocks.STONE, belowCore);
            helper.assertBlockNotPresent(NTBlocks.PRISMARINE_CRYSTAL.get(), core);
            helper.assertValueEqual(2, player.getMainHandItem().getCount(), "item kept when a filled position is blocked");

            helper.setBlock(belowCore, Blocks.AIR.defaultBlockState());
            helper.setBlock(aboveOldRange, Blocks.STONE.defaultBlockState());
            helper.placeAt(player, player.getMainHandItem(), floorClick, Direction.UP);
            helper.assertBlockPresent(NTBlocks.PRISMARINE_CRYSTAL.get(), core);
            BlockPos top = core.above(2);
            for (int i = 0; i < 6; i++) {
                if (i == 2) {
                    continue;
                }
                BlockPos pos = top.below(i);
                helper.assertBlockPresent(NTBlocks.PRISMARINE_CRYSTAL_PART.get(), pos);
                helper.assertValueEqual(i, helper.getBlockState(pos).getValue(PrismarineCrystalPartBlock.INDEX), "index at " + pos);
            }
            helper.assertBlockPresent(Blocks.STONE, aboveOldRange);
            helper.assertValueEqual(1, player.getMainHandItem().getCount(), "item consumed once the crystal is placed");
            helper.succeed();
        });
    }
}
