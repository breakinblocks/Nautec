package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.resonance.ResonanceNodeBlockEntity;
import org.jetbrains.annotations.Nullable;
import com.breakinblocks.nautec.content.resonance.ResonanceNodeBlock;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import com.breakinblocks.nautec.content.resonance.ResonanceNetwork;
import com.breakinblocks.nautec.content.resonance.ResonanceNetworks;
import com.breakinblocks.nautec.content.resonance.SatelliteArrayBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

public final class SatelliteTests {
    private static final int FEED = 1000;
    private static final float FEED_PURITY = 0.8F;

    private SatelliteTests() {
    }

    private static ServerPlayer player(GameTestHelper helper, String name) {
        return new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), name),
                ClientInformation.createDefault());
    }

    private static void openSky(GameTestHelper helper, BlockPos absolute) {
        ServerLevel level = helper.getLevel();
        for (int dy = 2; dy < 24; dy++) {
            BlockPos pos = absolute.above(dy);
            if (level.getBlockState(pos).is(Blocks.BARRIER)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    private static SatelliteArrayBlockEntity uplink(GameTestHelper helper, BlockPos relative, @Nullable ResonanceNetwork network) {
        BlockPos pos = helper.absolutePos(relative);
        helper.getLevel().setBlock(pos, NTBlocks.UPLINK_ARRAY.get().defaultBlockState(), Block.UPDATE_ALL);
        openSky(helper, pos);
        SatelliteArrayBlockEntity array = (SatelliteArrayBlockEntity) helper.getLevel().getBlockEntity(pos);
        array.setNetwork(network);
        return array;
    }

    private static ResonanceNodeBlockEntity node(GameTestHelper helper, BlockPos relative, @Nullable ResonanceNetwork network, boolean output) {
        return node(helper, relative, network, output, Direction.UP);
    }

    private static ResonanceNodeBlockEntity node(GameTestHelper helper, BlockPos relative, @Nullable ResonanceNetwork network, boolean output,
                                                 Direction facing) {
        BlockPos pos = helper.absolutePos(relative);
        helper.getLevel().setBlock(pos, NTBlocks.RESONANCE_NODE.get().defaultBlockState().setValue(ResonanceNodeBlock.FACING, facing), Block.UPDATE_ALL);
        ResonanceNodeBlockEntity node = (ResonanceNodeBlockEntity) helper.getLevel().getBlockEntity(pos);
        node.setNetwork(network);
        node.setOutput(output);
        return node;
    }

    private static void feed(GameTestHelper helper, SatelliteArrayBlockEntity uplink) {
        helper.onEachTick(() -> {
            uplink.receivePower(FEED, Direction.NORTH, uplink.getBlockPos().north());
            uplink.receiveNewPurity(FEED_PURITY, Direction.NORTH, uplink.getBlockPos().north());
        });
    }

    public static void register(NTTestRegistrar r) {
        r.add("satellite/output_nodes_share_the_uplink", 200, helper -> {
            ServerPlayer owner = player(helper, "SatSplit");
            ResonanceNetworks networks = ResonanceNetworks.get(helper.getLevel().getServer());
            ResonanceNetwork network = networks.create(owner, "Sat split").network();
            SatelliteArrayBlockEntity uplink = uplink(helper, new BlockPos(1, 1, 1), network);
            ResonanceNodeBlockEntity first = node(helper, new BlockPos(6, 1, 1), network, true);
            ResonanceNodeBlockEntity second = node(helper, new BlockPos(6, 1, 6), network, true);
            uplink.launch();
            feed(helper, uplink);
            helper.succeedWhen(() -> {
                helper.assertTrue(first.getApStored() > 0, "the first output node receives AP");
                helper.assertValueEqual(first.getApStored(), second.getApStored(), "equal priorities split the uplink evenly");
                networks.delete(owner, network.id());
            });
        });

        r.add("resonance_node/input_feeds_the_core_and_output_takes_from_it", 200, helper -> {
            ServerPlayer owner = player(helper, "NodeOwner");
            ResonanceNetworks networks = ResonanceNetworks.get(helper.getLevel().getServer());
            ResonanceNetwork network = networks.create(owner, "Node relay").network();
            SatelliteArrayBlockEntity core = uplink(helper, new BlockPos(1, 1, 1), network);
            core.launch();
            ResonanceNodeBlockEntity input = node(helper, new BlockPos(4, 1, 2), network, false);
            ResonanceNodeBlockEntity output = node(helper, new BlockPos(6, 1, 6), network, true);
            helper.onEachTick(() -> {
                input.receivePower(FEED, Direction.NORTH, input.getBlockPos().north());
                input.receiveNewPurity(FEED_PURITY, Direction.NORTH, input.getBlockPos().north());
            });
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertValueEqual(input.getPort().insert(5_000, tx), 5_000, "an input node takes FE from cables");
                helper.assertValueEqual(output.getPort().insert(5_000, tx), 0, "an output node refuses FE from cables");
                tx.commit();
            }
            helper.succeedWhen(() -> {
                helper.assertValueEqual(input.getStatus(), ResonanceNodeBlockEntity.STATUS_ONLINE, "input node status");
                helper.assertValueEqual(output.getStatus(), ResonanceNodeBlockEntity.STATUS_ONLINE, "output node status");
                helper.assertTrue(output.getApStored() > 0, "AP from the input node reaches the output node through the core");
                helper.assertTrue(Math.abs(output.getApPurity() - FEED_PURITY) < 0.001F, "purity carries through in one dimension, got " + output.getApPurity());
                helper.assertTrue(output.getEnergy().getAmountAsInt() > 0, "FE from the input node reaches the output node");
                networks.delete(owner, network.id());
            });
        });

        r.add("satellite/uplinks_buffer_ap_and_fe", 80, helper -> {
            ServerPlayer owner = player(helper, "SatBuffer");
            ResonanceNetworks networks = ResonanceNetworks.get(helper.getLevel().getServer());
            ResonanceNetwork network = networks.create(owner, "Sat buffer").network();
            SatelliteArrayBlockEntity uplink = uplink(helper, new BlockPos(1, 1, 1), network);
            uplink.launch();
            feed(helper, uplink);
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertValueEqual(uplink.getPort().insert(40_000, tx), 40_000, "an uplink takes FE from cables");
                helper.assertValueEqual(uplink.getPort().extract(40_000, tx), 0, "an uplink gives no FE back to cables");
                tx.commit();
            }
            helper.runAfterDelay(20, () -> {
                helper.assertTrue(uplink.getApStored() >= FEED * 10, "an uplink with no output node stores its beam, has " + uplink.getApStored());
                helper.assertTrue(Math.abs(uplink.getApPurity() - FEED_PURITY) < 0.001F, "the stored AP keeps its purity");
                helper.assertValueEqual(uplink.getEnergy().getAmountAsInt(), 40_000, "the FE stays until an output node wants it");
                helper.assertValueEqual(uplink.getStatus(), SatelliteArrayBlockEntity.STATUS_NO_OUTPUT, "an uplink with no output node says so");
                networks.delete(owner, network.id());
                helper.succeed();
            });
        });

        r.add("resonance_node/limit_holds_across_several_uplinks", 80, helper -> {
            ServerPlayer owner = player(helper, "NodeSplit");
            ResonanceNetworks networks = ResonanceNetworks.get(helper.getLevel().getServer());
            ResonanceNetwork network = networks.create(owner, "Node split").network();
            uplink(helper, new BlockPos(1, 1, 1), network).launch();
            uplink(helper, new BlockPos(7, 1, 1), network).launch();
            uplink(helper, new BlockPos(1, 1, 7), network).launch();
            ResonanceNodeBlockEntity input = node(helper, new BlockPos(4, 1, 4), network, false);
            input.setLimit(1_000);
            input.giveFe(50_000);
            int[] previous = {input.getEnergy().getAmountAsInt()};
            int[] most = {0};
            helper.onEachTick(() -> {
                int now = input.getEnergy().getAmountAsInt();
                most[0] = Math.max(most[0], previous[0] - now);
                previous[0] = now;
            });
            helper.succeedWhen(() -> {
                helper.assertTrue(previous[0] < 50_000, "waiting for the node to send");
                helper.assertTrue(previous[0] <= 40_000, "waiting for ten ticks of sending");
                helper.assertTrue(most[0] <= 1_000, "one tick sent " + most[0] + " FE past a 1,000 limit");
                networks.delete(owner, network.id());
            });
        });

        r.add("satellite/breaking_the_uplink_returns_the_satellite", 60, helper -> {
            ServerPlayer owner = player(helper, "SatBreak");
            ResonanceNetworks networks = ResonanceNetworks.get(helper.getLevel().getServer());
            ResonanceNetwork network = networks.create(owner, "Sat break").network();
            SatelliteArrayBlockEntity uplink = uplink(helper, new BlockPos(4, 1, 4), network);
            BlockPos pos = uplink.getBlockPos();
            helper.assertTrue(helper.getLevel().getBlockState(pos.above()).is(NTBlocks.SATELLITE_ARRAY_TOP.get()), "placing the array adds its top half");
            helper.assertTrue(uplink.launch(), "the first satellite launches");
            helper.assertFalse(uplink.launch(), "a second satellite does not");
            helper.getLevel().destroyBlock(pos, false);
            helper.assertTrue(helper.getLevel().getBlockState(pos.above()).isAir(), "the top half goes with the base");
            AABB around = new AABB(pos).inflate(3);
            boolean dropped = false;
            for (ItemEntity item : helper.getLevel().getEntitiesOfClass(ItemEntity.class, around)) {
                if (item.getItem().is(NTItems.PRISM_SATELLITE.get())) {
                    dropped = true;
                    item.discard();
                }
            }
            helper.assertTrue(dropped, "the launched satellite drops when the uplink breaks");
            networks.delete(owner, network.id());
            helper.succeed();
        });
    }
}
