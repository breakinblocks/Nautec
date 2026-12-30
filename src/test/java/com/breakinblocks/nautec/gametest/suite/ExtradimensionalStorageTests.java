package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.content.extradimensional.ExtradimensionalStorageBlockEntity;
import com.breakinblocks.nautec.content.resonance.ResonanceNetwork;
import com.breakinblocks.nautec.content.resonance.ResonanceNetworks;
import com.breakinblocks.nautec.content.resonance.ResonanceNodeBlock;
import com.breakinblocks.nautec.content.resonance.ResonanceNodeBlockEntity;
import com.breakinblocks.nautec.content.resonance.SatelliteArrayBlockEntity;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public final class ExtradimensionalStorageTests {
    private static final BlockPos CORE = new BlockPos(4, 1, 4);

    private ExtradimensionalStorageTests() {
    }

    private static ExtradimensionalStorageBlockEntity core(GameTestHelper helper) {
        helper.setBlock(CORE, NTBlocks.EXTRADIMENSIONAL_STORAGE.get());
        return helper.getBlockEntity(CORE, ExtradimensionalStorageBlockEntity.class);
    }

    private static @Nullable EnergyHandler energy(GameTestHelper helper, BlockPos relative, Direction side) {
        return helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(relative), side);
    }

    private static ServerPlayer player(GameTestHelper helper, String name) {
        return new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), name),
                ClientInformation.createDefault());
    }

    public static void register(NTTestRegistrar r) {
        r.add("extradimensional/single_block_is_tier_one_with_side_ports", 20, helper -> {
            ExtradimensionalStorageBlockEntity storage = core(helper);
            helper.assertValueEqual(storage.tier(), 1, "a lone core is tier 1");
            helper.assertValueEqual(storage.capacity(), NTConfig.extradimensionalCapacity[0], "tier 1 capacity");
            EnergyHandler north = energy(helper, CORE, Direction.NORTH);
            helper.assertTrue(north != null, "a tier 1 core is its own port on the north side");
            helper.assertTrue(energy(helper, CORE, Direction.UP) == null, "no port on top");
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertValueEqual(north.insert(1_000, tx), 1_000, "an input port takes FE");
                helper.assertValueEqual(north.extract(1_000, tx), 0, "an input port gives none back");
                tx.commit();
            }
            helper.assertValueEqual(storage.getStored(), 1_000L, "stored after a committed insert");
            try (Transaction tx = Transaction.openRoot()) {
                north.insert(5_000, tx);
            }
            helper.assertValueEqual(storage.getStored(), 1_000L, "an aborted insert leaves nothing behind");
            storage.setMode(Direction.NORTH, ExtradimensionalStorageBlockEntity.PortMode.OUTPUT);
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertValueEqual(north.insert(1_000, tx), 0, "an output port takes nothing");
                helper.assertValueEqual(north.extract(400, tx), 400, "an output port gives FE");
                tx.commit();
            }
            helper.assertValueEqual(storage.getStored(), 600L, "stored after extracting");
            helper.succeed();
        });

        r.add("extradimensional/breaking_the_core_keeps_its_charge", 20, helper -> {
            ExtradimensionalStorageBlockEntity storage = core(helper);
            storage.setStored(123_456_789L);
            ServerLevel level = helper.getLevel();
            BlockPos pos = helper.absolutePos(CORE);
            List<ItemStack> drops = Block.getDrops(level.getBlockState(pos), level, pos, storage);
            helper.assertValueEqual(drops.size(), 1, "the core drops itself");
            helper.assertValueEqual(drops.get(0).get(NTDataComponents.STORED_FE.get()), 123_456_789L, "with its FE");
            helper.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
            level.setBlock(helper.absolutePos(new BlockPos(1, 1, 1)), NTBlocks.EXTRADIMENSIONAL_STORAGE.get().defaultBlockState(), Block.UPDATE_ALL);
            ExtradimensionalStorageBlockEntity placed = helper.getBlockEntity(new BlockPos(1, 1, 1), ExtradimensionalStorageBlockEntity.class);
            placed.applyComponentsFromItemStack(drops.get(0));
            helper.assertValueEqual(placed.getStored(), 123_456_789L, "placing it back restores the FE");
            helper.succeed();
        });

        r.add("extradimensional/an_output_port_pushes_into_its_neighbour", 60, helper -> {
            ExtradimensionalStorageBlockEntity storage = core(helper);
            BlockPos converterPos = CORE.east();
            helper.setBlock(converterPos, NTBlocks.ENERGY_CONVERTER.get());
            storage.setStored(10_000);
            storage.setMode(Direction.EAST, ExtradimensionalStorageBlockEntity.PortMode.OUTPUT);
            helper.succeedWhen(() -> {
                EnergyHandler converter = energy(helper, converterPos, Direction.WEST);
                helper.assertTrue(converter != null && converter.getAmountAsLong() > 0, "the converter receives FE");
                helper.assertValueEqual(storage.getStored() + converter.getAmountAsLong(), 10_000L, "no FE is made or lost");
            });
        });

        r.add("extradimensional/network_stores_surplus_and_covers_demand", 200, helper -> {
            ServerPlayer owner = player(helper, "Extradimensional");
            ResonanceNetworks networks = ResonanceNetworks.get(helper.getLevel().getServer());
            ResonanceNetwork network = networks.create(owner, "Extradimensional").network();
            BlockPos uplinkPos = helper.absolutePos(new BlockPos(1, 1, 1));
            helper.getLevel().setBlock(uplinkPos, NTBlocks.UPLINK_ARRAY.get().defaultBlockState(), Block.UPDATE_ALL);
            for (int dy = 2; dy < 24; dy++) {
                if (helper.getLevel().getBlockState(uplinkPos.above(dy)).is(Blocks.BARRIER)) {
                    helper.getLevel().setBlock(uplinkPos.above(dy), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
            SatelliteArrayBlockEntity uplink = (SatelliteArrayBlockEntity) helper.getLevel().getBlockEntity(uplinkPos);
            uplink.setNetwork(network);
            uplink.launch();
            ExtradimensionalStorageBlockEntity storage = core(helper);
            storage.setNetwork(network);
            BlockPos inputPos = new BlockPos(7, 1, 1);
            helper.setBlock(inputPos, NTBlocks.RESONANCE_NODE.get().defaultBlockState().setValue(ResonanceNodeBlock.FACING, Direction.UP));
            ResonanceNodeBlockEntity input = helper.getBlockEntity(inputPos, ResonanceNodeBlockEntity.class);
            input.setNetwork(network);
            input.giveFe(50_000);
            ResonanceNodeBlockEntity[] output = new ResonanceNodeBlockEntity[1];
            helper.startSequence()
                    .thenWaitUntil(() -> helper.assertValueEqual(storage.getStored(), 50_000L, "the storage takes the FE no output node wants"))
                    .thenExecute(() -> {
                        BlockPos outputPos = new BlockPos(7, 1, 7);
                        helper.setBlock(outputPos, NTBlocks.RESONANCE_NODE.get().defaultBlockState().setValue(ResonanceNodeBlock.FACING, Direction.UP));
                        output[0] = helper.getBlockEntity(outputPos, ResonanceNodeBlockEntity.class);
                        output[0].setNetwork(network);
                        output[0].setOutput(true);
                    })
                    .thenWaitUntil(() -> helper.assertTrue(output[0].getEnergy().getAmountAsInt() > 0, "the output node is fed from the storage"))
                    .thenExecute(() -> {
                        long delivered = output[0].getEnergy().getAmountAsInt();
                        long drawn = 50_000L - storage.getStored();
                        helper.assertTrue(drawn >= delivered, "the storage paid at least what was delivered, " + drawn + " for " + delivered);
                        networks.delete(owner, network.id());
                    })
                    .thenSucceed();
        });
    }
}
