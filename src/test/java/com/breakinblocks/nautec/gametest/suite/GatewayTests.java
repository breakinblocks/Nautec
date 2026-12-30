package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.api.gateways.GatewayAddress;
import com.breakinblocks.nautec.api.gateways.GatewayIndex;
import com.breakinblocks.nautec.api.gateways.GatewayRing;
import com.breakinblocks.nautec.api.gateways.PackedGateway;
import com.breakinblocks.nautec.api.utils.HorizontalDirection;
import com.breakinblocks.nautec.content.blockentities.GatewayBlockEntity;
import com.breakinblocks.nautec.content.blocks.GatewayBlock;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import com.breakinblocks.nautec.registries.NTMultiblocks;
import com.breakinblocks.nautec.utils.MultiblockHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class GatewayTests {
    private static final Identifier ARENA = Nautec.rl("empty_34x16x14");
    private static final BlockPos CORE_A = new BlockPos(6, 1, 6);
    private static final BlockPos CORE_B = new BlockPos(25, 1, 6);

    private GatewayTests() {
    }

    private static GatewayAddress unique(int id) {
        return GatewayAddress.unpack(3000 + id);
    }

    private static GatewayBlockEntity ring(GameTestHelper helper, BlockPos relativeCore, GatewayAddress address) {
        return ringAt(helper, helper.absolutePos(relativeCore), address);
    }

    private static GatewayBlockEntity ringAt(GameTestHelper helper, BlockPos core, GatewayAddress address) {
        ServerLevel level = helper.getLevel();
        level.setBlockAndUpdate(core, NTBlocks.GATEWAY.get().defaultBlockState());
        for (BlockPos cell : GatewayRing.ringCells(core, HorizontalDirection.NORTH)) {
            level.setBlockAndUpdate(cell, NTBlocks.GATEWAY_RING.get().defaultBlockState());
        }
        if (!(level.getBlockEntity(core) instanceof GatewayBlockEntity gateway)) {
            throw helper.assertionException("Expected a GatewayBlockEntity at " + core);
        }
        gateway.markPlacedByPlayer();
        gateway.setAddress(address);
        if (!MultiblockHelper.form(NTMultiblocks.GATEWAY.get(), core, level)) {
            throw helper.assertionException("The ring around " + core + " did not form");
        }
        return gateway;
    }

    private static void keepAwake(GameTestHelper helper, GatewayBlockEntity... rings) {
        helper.onEachTick(() -> {
            for (GatewayBlockEntity ring : rings) {
                ring.wake(20);
                ring.setEnergy(GatewayBlockEntity.ENERGY_CAPACITY);
            }
        });
    }

    private static Player sneakingWith(GameTestHelper helper, ItemStack stack) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.setShiftKeyDown(true);
        return player;
    }

    private static BlockHitResult hitOn(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false);
    }

    private static ItemEntity launch(GameTestHelper helper, Vec3 relative, Vec3 velocity) {
        Vec3 at = helper.absoluteVec(relative);
        ItemEntity item = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, new ItemStack(Items.PRISMARINE_SHARD), velocity.x, velocity.y, velocity.z);
        item.setNoGravity(true);
        item.setPickUpDelay(32767);
        helper.getLevel().addFreshEntity(item);
        return item;
    }

    private static Vec3 centre(GameTestHelper helper, BlockPos relativeCore) {
        return GatewayRing.centre(helper.absolutePos(relativeCore));
    }

    private static void fillWall(GameTestHelper helper, BlockPos relativeCore, int z, BlockState state) {
        for (int x = -2; x <= 2; x++) {
            for (int y = 4; y <= 8; y++) {
                helper.setBlock(new BlockPos(relativeCore.getX() + x, relativeCore.getY() + y, z), state);
            }
        }
    }

    public static void register(NTTestRegistrar r) {
        r.add("gateway/fully_blocked_exit_leaves_the_traveller", ARENA, 100, 0, helper -> {
            GatewayAddress code = unique(11);
            GatewayBlockEntity a = ring(helper, CORE_A, code);
            GatewayBlockEntity b = ring(helper, CORE_B, code);
            keepAwake(helper, a);
            fillWall(helper, CORE_B, CORE_B.getZ() + 1, Blocks.STONE.defaultBlockState());
            fillWall(helper, CORE_B, CORE_B.getZ() - 1, Blocks.STONE.defaultBlockState());
            ItemEntity[] item = new ItemEntity[1];
            helper.startSequence()
                    .thenWaitUntil(() -> helper.assertTrue(a.isOpen() && b.isLinked(), "Waiting for the near ring to open"))
                    .thenExecute(() -> item[0] = launch(helper, new Vec3(6.5, 7.5, 3.5), new Vec3(0, 0, 0.35)))
                    .thenIdle(30)
                    .thenExecute(() -> {
                        helper.assertTrue(item[0].position().distanceTo(centre(helper, CORE_A)) < 6.0, "A blocked exit should leave the item near its own ring");
                        helper.assertFalse(item[0].isOnPortalCooldown(), "Failed travel must not apply cooldown");
                    })
                    .thenSucceed();
        });

        r.add("gateway/forgets_a_missing_unloaded_partner", ARENA, 120, 0, helper -> {
            ServerLevel level = helper.getLevel();
            BlockPos far = helper.absolutePos(CORE_A).offset(0, 0, 2048);
            helper.assertFalse(level.isLoaded(far), "The far position should start unloaded");
            GatewayAddress code = unique(13);
            GatewayBlockEntity a = ring(helper, CORE_A, code);
            GatewayIndex.get(level).put(far, code);
            keepAwake(helper, a);
            ItemEntity[] item = new ItemEntity[1];
            helper.startSequence()
                    .thenWaitUntil(() -> helper.assertTrue(a.isOpen(), "The ring trusts the unloaded index entry until something travels"))
                    .thenExecute(() -> item[0] = launch(helper, new Vec3(6.5, 7.5, 3.5), new Vec3(0, 0, 0.35)))
                    .thenIdle(30)
                    .thenExecute(() -> {
                        helper.assertTrue(GatewayIndex.get(level).addressAt(far) == null,
                                "An index entry with no ring behind it should be dropped once its chunk is checked");
                        helper.assertFalse(item[0].isOnPortalCooldown(), "Failed travel must not apply cooldown");
                    })
                    .thenSucceed();
        });

        r.add("gateway/travels_to_an_unloaded_partner", ARENA, 900, 0, helper -> {
            ServerLevel level = helper.getLevel();
            BlockPos far = helper.absolutePos(CORE_A).offset(1024, 0, 0);
            GatewayAddress code = unique(14);
            GatewayBlockEntity a = ring(helper, CORE_A, code);
            keepAwake(helper, a);
            ItemEntity[] item = new ItemEntity[1];
            helper.startSequence()
                    .thenExecute(() -> {
                        for (BlockPos pos : BlockPos.betweenClosed(far.offset(-7, 0, -3), far.offset(7, 13, 3))) {
                            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                        }
                        ringAt(helper, far, code);
                    })
                    .thenWaitUntil(() -> helper.assertFalse(level.isLoaded(far), "Waiting for the far ring's chunk to unload"))
                    .thenWaitUntil(() -> helper.assertTrue(a.isOpen(), "The near ring should open towards the unloaded ring"))
                    .thenExecute(() -> item[0] = launch(helper, new Vec3(6.5, 7.5, 3.5), new Vec3(0, 0, 0.35)))
                    .thenWaitUntil(() -> helper.assertTrue(item[0].position().distanceTo(GatewayRing.centre(far)) < 4.0,
                            "The item should have travelled to the unloaded ring at " + far + ", but is at " + item[0].position()))
                    .thenExecute(() -> {
                        item[0].discard();
                        if (level.getBlockEntity(far) instanceof GatewayBlockEntity partner) {
                            partner.unformRing();
                        }
                        for (BlockPos cell : GatewayRing.ringCells(far, HorizontalDirection.NORTH)) {
                            level.setBlockAndUpdate(cell, Blocks.AIR.defaultBlockState());
                        }
                        level.setBlockAndUpdate(far, Blocks.AIR.defaultBlockState());
                    })
                    .thenSucceed();
        });

        r.add("gateway/old_pad_never_breaks_blocks_to_heal", ARENA, 260, 0, helper -> {
            BlockPos core = helper.absolutePos(CORE_A);
            BlockPos inNorthPlane = GatewayRing.cellPos(core, HorizontalDirection.NORTH, GatewayRing.CENTRE, 12);
            BlockPos inEastPlane = GatewayRing.cellPos(core, HorizontalDirection.EAST, 0, GatewayRing.CENTRE);
            helper.getLevel().setBlockAndUpdate(inNorthPlane, Blocks.STONE.defaultBlockState());
            helper.getLevel().setBlockAndUpdate(inEastPlane, Blocks.STONE.defaultBlockState());
            helper.setBlock(CORE_A, NTBlocks.GATEWAY.get().defaultBlockState());
            GatewayBlockEntity pad = helper.getBlockEntity(CORE_A, GatewayBlockEntity.class);
            helper.runAfterDelay(220, () -> {
                helper.assertFalse(pad.isFormed(), "A blocked pad should not form");
                helper.assertTrue(helper.getLevel().getBlockState(inNorthPlane).is(Blocks.STONE), "The blocking stone should be untouched");
                helper.assertTrue(helper.getLevel().getBlockState(inEastPlane).is(Blocks.STONE), "The blocking stone should be untouched");
                helper.assertTrue(pad.getBlockedAt() != null, "The pad should report what blocks it");
                for (BlockPos cell : GatewayRing.ringCells(core, HorizontalDirection.NORTH)) {
                    helper.assertFalse(helper.getLevel().getBlockState(cell).is(NTBlocks.GATEWAY_RING.get()), "No segments should be placed when blocked");
                }
                helper.succeed();
            });
        });

        r.add("gateway/wrench_packs_the_ring", ARENA, 40, 0, helper -> {
            GatewayAddress code = unique(25);
            GatewayBlockEntity gateway = ring(helper, CORE_A, code);
            BlockPos core = helper.absolutePos(CORE_A);
            Player player = sneakingWith(helper, new ItemStack(NTItems.AQUARINE_WRENCH.get()));
            BlockPos part = GatewayRing.cellPos(core, HorizontalDirection.NORTH, GatewayRing.CENTRE, 12);
            GatewayBlock.useOnRing(player.getMainHandItem(), helper.getLevel(), gateway, player, hitOn(part));
            helper.assertTrue(helper.getLevel().getBlockState(core).isAir(), "The core should be gone after packing");
            for (BlockPos cell : GatewayRing.ringCells(core, HorizontalDirection.NORTH)) {
                helper.assertTrue(helper.getLevel().getBlockState(cell).isAir(), "Packed cell at " + cell + " should be empty");
            }
            ItemStack packed = ItemStack.EMPTY;
            for (ItemStack stack : player.getInventory()) {
                if (stack.is(NTBlocks.GATEWAY.asItem())) {
                    packed = stack;
                }
            }
            helper.assertFalse(packed.isEmpty(), "The player should get the packed gateway");
            helper.assertTrue(packed.has(NTDataComponents.GATEWAY_PACKED.get()), "The item should carry a packed ring");
            helper.assertValueEqual(code, packed.get(NTDataComponents.GATEWAY_ADDRESS.get()), "address kept on the packed gateway");
            helper.assertTrue(GatewayIndex.get(helper.getLevel()).addressAt(core) == null, "A packed ring should leave the index");
            helper.succeed();
        });

        r.add("gateway/packed_gateway_waits_when_blocked", ARENA, 200, 0, helper -> {
            ItemStack packed = new ItemStack(NTBlocks.GATEWAY.asItem());
            packed.set(NTDataComponents.GATEWAY_PACKED.get(), PackedGateway.CRAFTED);
            BlockPos core = helper.absolutePos(CORE_A);
            BlockPos blocker = GatewayRing.cellPos(core, HorizontalDirection.NORTH, GatewayRing.CENTRE, 12);
            helper.getLevel().setBlockAndUpdate(blocker, Blocks.STONE.defaultBlockState());
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setYRot(0F);
            player.setItemInHand(InteractionHand.MAIN_HAND, packed);
            helper.placeAt(player, packed, CORE_A.below(), Direction.UP);
            GatewayBlockEntity gateway = helper.getBlockEntity(CORE_A, GatewayBlockEntity.class);
            helper.assertFalse(gateway.isFormed(), "A blocked packed gateway should wait as a bare core");
            helper.assertTrue(helper.getLevel().getBlockState(blocker).is(Blocks.STONE), "Unpacking should never break the blocking block");
            helper.getLevel().setBlockAndUpdate(blocker, Blocks.AIR.defaultBlockState());
            helper.succeedWhen(() -> {
                helper.assertTrue(gateway.isFormed(), "Clearing the block should let the ring finish");
                helper.assertValueEqual(HorizontalDirection.NORTH, gateway.getMultiblockData().direction(), "It should still face the placer");
            });
        });
    }
}
