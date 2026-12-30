package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.capabilities.NTCapabilities;
import com.breakinblocks.nautec.capabilities.power.IPowerStorage;
import com.breakinblocks.nautec.content.blockentities.CreativePowerSourceBlockEntity;
import com.breakinblocks.nautec.content.blockentities.EnergyConverterBlockEntity;
import com.breakinblocks.nautec.content.blockentities.LaserJunctionBlockEntity;
import com.breakinblocks.nautec.content.blockentities.PrismarineLaserRelayBlockEntity;
import com.breakinblocks.nautec.content.blockentities.MixerBlockEntity;
import com.breakinblocks.nautec.content.blockentities.multiblock.semi.PrismarineCrystalBlockEntity;
import com.breakinblocks.nautec.content.blockentities.multiblock.semi.PrismarineCrystalPartBlockEntity;
import com.breakinblocks.nautec.content.blocks.LaserJunctionBlock;
import com.breakinblocks.nautec.content.blocks.PrismarineLaserRelayBlock;
import com.breakinblocks.nautec.content.blocks.multiblock.semi.PrismarineCrystalPartBlock;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class PowerAndLaserTests {
    private static final BlockPos SOURCE_POS = new BlockPos(2, 1, 4);

    private PowerAndLaserTests() {
    }

    static void placeShieldedSource(GameTestHelper helper, BlockPos pos, Direction... openDirections) {
        helper.setBlock(pos, NTBlocks.CREATIVE_POWER_SOURCE.get().defaultBlockState());
        Set<Direction> open = Set.of(openDirections);
        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN || open.contains(direction)) {
                continue;
            }
            helper.setBlock(pos.relative(direction, 2), Blocks.STONE.defaultBlockState());
        }
    }

    private static void assertPurityNear(GameTestHelper helper, float expected, float actual, String what) {
        if (Math.abs(expected - actual) > 1.0e-3f) {
            helper.fail(what + ": expected " + expected + " but was " + actual);
        }
    }

    private static MixerBlockEntity mixer(GameTestHelper helper, BlockPos pos) {
        MixerBlockEntity mixer = helper.getBlockEntity(pos, MixerBlockEntity.class);
        if (mixer == null) {
            throw helper.assertionException("Expected MixerBlockEntity at " + pos);
        }
        return mixer;
    }

    private static void placeJunction(GameTestHelper helper, BlockPos pos, Direction output, Direction... inputs) {
        helper.setBlock(pos, NTBlocks.LASER_JUNCTION.get().defaultBlockState());
        LaserJunctionBlockEntity junction = junction(helper, pos);
        junction.getLaserOutputs().add(output);
        for (Direction input : inputs) {
            junction.getLaserInputs().add(input);
        }
    }

    private static void placeJunctionLoop(GameTestHelper helper, BlockPos entry) {
        placeJunction(helper, entry, Direction.SOUTH, Direction.WEST, Direction.EAST);
        placeJunction(helper, entry.south(3), Direction.EAST, Direction.NORTH);
        placeJunction(helper, entry.south(3).east(3), Direction.NORTH, Direction.WEST);
        placeJunction(helper, entry.east(3), Direction.WEST, Direction.SOUTH);
    }

    private static LaserJunctionBlockEntity junction(GameTestHelper helper, BlockPos pos) {
        LaserJunctionBlockEntity junction = helper.getBlockEntity(pos, LaserJunctionBlockEntity.class);
        if (junction == null) {
            throw helper.assertionException("Expected LaserJunctionBlockEntity at " + pos);
        }
        return junction;
    }

    private static IPowerStorage batteryStorage(GameTestHelper helper, ItemStack stack) {
        IPowerStorage storage = stack.getCapability(NTCapabilities.PowerStorage.ITEM);
        if (storage == null) {
            throw helper.assertionException("Prismatic battery did not expose item power capability");
        }
        return storage;
    }

    public static void register(NTTestRegistrar r) {
        r.add("power/item_fill_respects_max_input_and_capacity", 20, helper -> {
            ItemStack stack = new ItemStack(NTItems.PRISMATIC_BATTERY.get());
            IPowerStorage storage = batteryStorage(helper, stack);

            helper.assertValueEqual(0, storage.getPowerStored(), "initial stored power");
            helper.assertValueEqual(10000, storage.getPowerCapacity(), "battery capacity");
            helper.assertValueEqual(128, storage.getMaxInput(), "battery max input");

            helper.assertValueEqual(128, storage.tryFillPower(500, false), "fill clamped to max input");
            helper.assertValueEqual(128, storage.getPowerStored(), "stored after clamped fill");

            helper.assertValueEqual(0, storage.tryFillPower(0, false), "fill of zero");
            helper.assertValueEqual(0, storage.tryFillPower(-5, false), "fill of negative");

            storage.setPowerStored(9990);
            helper.assertValueEqual(10, storage.tryFillPower(500, false), "fill clamped to remaining capacity");
            helper.assertValueEqual(10000, storage.getPowerStored(), "stored at capacity");
            helper.assertValueEqual(0, storage.tryFillPower(1, false), "fill when full");

            helper.succeed();
        });

        r.add("power/item_drain_respects_max_output", 20, helper -> {
            ItemStack stack = new ItemStack(NTItems.PRISMATIC_BATTERY.get());
            IPowerStorage storage = batteryStorage(helper, stack);
            helper.assertValueEqual(100, storage.getMaxOutput(), "battery max output");

            storage.setPowerStored(500);
            helper.assertValueEqual(40, storage.tryDrainPower(40, false), "partial drain");
            helper.assertValueEqual(460, storage.getPowerStored(), "stored after partial drain");

            helper.assertValueEqual(100, storage.tryDrainPower(500, false), "drain clamped to max output");
            helper.assertValueEqual(360, storage.getPowerStored(), "stored after clamped drain");

            storage.setPowerStored(30);
            helper.assertValueEqual(30, storage.tryDrainPower(500, false), "drain clamped to stored power");
            helper.assertValueEqual(0, storage.getPowerStored(), "stored after emptying");
            helper.assertValueEqual(0, storage.tryDrainPower(5, false), "drain when empty");

            helper.succeed();
        });

        r.add("power/simulate_does_not_mutate", 20, helper -> {
            ItemStack stack = new ItemStack(NTItems.PRISMATIC_BATTERY.get());
            IPowerStorage storage = batteryStorage(helper, stack);

            helper.assertValueEqual(128, storage.tryFillPower(500, true), "simulated fill result");
            helper.assertValueEqual(0, storage.getPowerStored(), "stored unchanged after simulated fill");

            storage.setPowerStored(250);
            helper.assertValueEqual(100, storage.tryDrainPower(500, true), "simulated drain result");
            helper.assertValueEqual(250, storage.getPowerStored(), "stored unchanged after simulated drain");

            helper.succeed();
        });

        r.add("power/purity_get_set_persists", 20, helper -> {
            ItemStack stack = new ItemStack(NTItems.PRISMATIC_BATTERY.get());
            IPowerStorage storage = batteryStorage(helper, stack);

            helper.assertValueEqual(0.0f, storage.getPurity(), "initial purity");
            storage.setPurity(0.5f);
            helper.assertValueEqual(0.5f, storage.getPurity(), "purity after set");

            storage.setPowerStored(64);
            helper.assertValueEqual(0.5f, storage.getPurity(), "purity preserved after power change");
            helper.assertValueEqual(64, storage.getPowerStored(), "stored preserved after purity set");

            IPowerStorage freshWrapper = batteryStorage(helper, stack);
            helper.assertValueEqual(0.5f, freshWrapper.getPurity(), "purity persisted in data component");

            helper.succeed();
        });

        r.add("laser/junction_keeps_power_during_extra_ticks", 80, helper -> {
            BlockPos junctionPos = SOURCE_POS.east(2);
            BlockPos mixerPos = junctionPos.east(2);
            placeShieldedSource(helper, SOURCE_POS, Direction.EAST);
            helper.getBlockEntity(SOURCE_POS, CreativePowerSourceBlockEntity.class).setPurity(1.5f);
            placeJunction(helper, junctionPos, Direction.EAST, Direction.WEST);
            LaserJunctionBlockEntity junction = junction(helper, junctionPos);
            helper.setBlock(mixerPos, NTBlocks.MIXER.get().defaultBlockState());

            // Simulate three accelerator ticks per game tick once the beam has connected.
            for (int tick = 30; tick < 35; tick++) {
                helper.runAfterDelay(tick, () -> {
                    for (int extra = 0; extra < 3; extra++) {
                        junction.commonTick();
                    }
                    helper.assertValueEqual(100, mixer(helper, mixerPos).getPower(), "power through accelerated junction");
                    assertPurityNear(helper, 1.5f, mixer(helper, mixerPos).getPurity(), "purity through accelerated junction");
                });
            }
            helper.runAfterDelay(35, () -> helper.setBlock(SOURCE_POS, Blocks.AIR.defaultBlockState()));
            helper.runAfterDelay(45, () -> {
                helper.assertValueEqual(0, mixer(helper, mixerPos).getPower(), "power after removing source");
                helper.succeed();
            });
        });

        r.add("laser/junction_loop_does_not_amplify", 200, helper -> {
            BlockPos entry = new BlockPos(4, 1, 4);
            BlockPos last = new BlockPos(7, 1, 4);
            placeShieldedSource(helper, SOURCE_POS, Direction.EAST);
            placeJunctionLoop(helper, entry);

            helper.runAfterDelay(80, () -> {
                helper.assertValueEqual(100, junction(helper, entry).getPower(), "entry junction carries only the source");
                helper.assertValueEqual(100, junction(helper, last).getPower(), "last junction in the loop");
                helper.assertTrue(junction(helper, last).loopsBack(Direction.WEST), "beam back into the entry junction is cut");
                helper.assertFalse(junction(helper, last).shouldRender(Direction.WEST), "cut beam is not drawn");
            });

            helper.runAfterDelay(160, () -> {
                helper.assertValueEqual(100, junction(helper, entry).getPower(), "entry junction after many more laps");
                helper.assertValueEqual(100, junction(helper, last).getPower(), "last junction after many more laps");
                helper.succeed();
            });
        });

        r.add("laser/junction_loop_empties_without_its_source", 200, helper -> {
            BlockPos entry = new BlockPos(4, 1, 4);
            placeShieldedSource(helper, SOURCE_POS, Direction.EAST);
            placeJunctionLoop(helper, entry);

            helper.runAfterDelay(80, () -> {
                helper.assertValueEqual(100, junction(helper, entry).getPower(), "loop is powered while the source runs");
                helper.setBlock(SOURCE_POS, Blocks.AIR.defaultBlockState());
            });

            helper.runAfterDelay(160, () -> {
                for (BlockPos pos : List.of(entry, new BlockPos(4, 1, 7), new BlockPos(7, 1, 7), new BlockPos(7, 1, 4))) {
                    helper.assertValueEqual(0, junction(helper, pos).getPower(), "junction at " + pos + " after the source is gone");
                }
                helper.succeed();
            });
        });

        r.add("laser/junction_splits_without_purity_loss", 120, helper -> {
            BlockPos northMixer = new BlockPos(4, 1, 2);
            BlockPos southMixer = new BlockPos(4, 1, 6);
            placeShieldedSource(helper, SOURCE_POS, Direction.EAST);
            placeJunction(helper, new BlockPos(4, 1, 4), Direction.NORTH, Direction.WEST);
            junction(helper, new BlockPos(4, 1, 4)).getLaserOutputs().add(Direction.SOUTH);
            helper.setBlock(northMixer, NTBlocks.MIXER.get().defaultBlockState());
            helper.setBlock(southMixer, NTBlocks.MIXER.get().defaultBlockState());

            CreativePowerSourceBlockEntity source = helper.getBlockEntity(SOURCE_POS, CreativePowerSourceBlockEntity.class);
            source.setPurity(2.0f);

            helper.runAfterDelay(80, () -> {
                helper.assertValueEqual(50, mixer(helper, northMixer).getPower(), "north branch power");
                helper.assertValueEqual(50, mixer(helper, southMixer).getPower(), "south branch power");
                assertPurityNear(helper, 2.0f, mixer(helper, northMixer).getPurity(), "purity on a split branch");
                helper.succeed();
            });
        });

        r.add("laser/junction_limit_sends_the_rest_onward", 120, helper -> {
            BlockPos northMixer = new BlockPos(4, 1, 2);
            BlockPos southMixer = new BlockPos(4, 1, 6);
            placeShieldedSource(helper, SOURCE_POS, Direction.EAST);
            placeJunction(helper, new BlockPos(4, 1, 4), Direction.NORTH, Direction.WEST);
            LaserJunctionBlockEntity split = junction(helper, new BlockPos(4, 1, 4));
            split.getLaserOutputs().add(Direction.SOUTH);
            split.setOutputLimit(Direction.NORTH, 20);
            helper.setBlock(northMixer, NTBlocks.MIXER.get().defaultBlockState());
            helper.setBlock(southMixer, NTBlocks.MIXER.get().defaultBlockState());
            helper.succeedWhen(() -> {
                helper.assertValueEqual(20, mixer(helper, northMixer).getPower(), "the capped branch");
                helper.assertValueEqual(80, mixer(helper, southMixer).getPower(), "the uncapped branch gets the rest");
            });
        });

        registerCrystal(r);
        registerEnergyBridge(r);
    }

    private static void registerCrystal(NTTestRegistrar r) {

        r.add("crystal/both_ends_feeding_split_power", 100, helper -> {
            BlockPos corePos = new BlockPos(4, 5, 4);
            placeCrystal(helper, corePos);
            helper.setBlock(corePos.above(3), NTBlocks.PRISMARINE_RELAY.get().defaultBlockState()
                    .setValue(PrismarineLaserRelayBlock.FACING, Direction.UP));
            helper.setBlock(corePos.below(4), NTBlocks.PRISMARINE_RELAY.get().defaultBlockState()
                    .setValue(PrismarineLaserRelayBlock.FACING, Direction.DOWN));
            placeShieldedSource(helper, new BlockPos(2, 5, 4), Direction.EAST);

            helper.runAfterDelay(60, () -> {
                helper.assertValueEqual(100, helper.getBlockEntity(corePos, PrismarineCrystalBlockEntity.class).getPower(), "core received power");
                PrismarineCrystalPartBlockEntity top = helper.getBlockEntity(corePos.above(2), PrismarineCrystalPartBlockEntity.class);
                PrismarineCrystalPartBlockEntity bottom = helper.getBlockEntity(corePos.below(3), PrismarineCrystalPartBlockEntity.class);
                helper.assertTrue(top.feedsTarget() && bottom.feedsTarget(), "both ends feed a relay");
                helper.assertValueEqual(50, top.getPowerToTransfer(), "top part output");
                helper.assertValueEqual(50, bottom.getPowerToTransfer(), "bottom part output");
                helper.assertValueEqual(50, helper.getBlockEntity(corePos.above(3), PrismarineLaserRelayBlockEntity.class).getPower(), "top relay power");
                helper.assertValueEqual(50, helper.getBlockEntity(corePos.below(4), PrismarineLaserRelayBlockEntity.class).getPower(), "bottom relay power");
                helper.succeed();
            });
        });

        r.add("crystal/one_end_feeding_keeps_full_power", 100, helper -> {
            BlockPos corePos = new BlockPos(4, 5, 4);
            placeCrystal(helper, corePos);
            helper.setBlock(corePos.above(3), NTBlocks.PRISMARINE_RELAY.get().defaultBlockState()
                    .setValue(PrismarineLaserRelayBlock.FACING, Direction.UP));
            placeShieldedSource(helper, new BlockPos(2, 5, 4), Direction.EAST);

            helper.runAfterDelay(60, () -> {
                PrismarineCrystalPartBlockEntity top = helper.getBlockEntity(corePos.above(2), PrismarineCrystalPartBlockEntity.class);
                PrismarineCrystalPartBlockEntity bottom = helper.getBlockEntity(corePos.below(3), PrismarineCrystalPartBlockEntity.class);
                helper.assertTrue(top.feedsTarget(), "top end feeds a relay");
                helper.assertFalse(bottom.feedsTarget(), "bottom end fires into the floor");
                helper.assertValueEqual(100, top.getPowerToTransfer(), "top part output");
                helper.assertValueEqual(100, helper.getBlockEntity(corePos.above(3), PrismarineLaserRelayBlockEntity.class).getPower(), "top relay power");
                helper.succeed();
            });
        });

        r.add("crystal/junction_without_that_input_takes_nothing_from_the_beam", 200, helper -> {
            BlockPos corePos = new BlockPos(4, 5, 4);
            BlockPos junctionPos = corePos.above(3);
            BlockPos downstreamPos = junctionPos.east(2);
            BlockPos bottomRelayPos = corePos.below(4);
            placeCrystal(helper, corePos);
            placeJunction(helper, junctionPos, Direction.EAST);
            helper.setBlock(downstreamPos, NTBlocks.PRISMARINE_RELAY.get().defaultBlockState()
                    .setValue(PrismarineLaserRelayBlock.FACING, Direction.EAST));
            helper.setBlock(bottomRelayPos, NTBlocks.PRISMARINE_RELAY.get().defaultBlockState()
                    .setValue(PrismarineLaserRelayBlock.FACING, Direction.DOWN));
            placeShieldedSource(helper, new BlockPos(2, 5, 4), Direction.EAST);

            helper.runAfterDelay(60, () -> {
                PrismarineCrystalPartBlockEntity top = helper.getBlockEntity(corePos.above(2), PrismarineCrystalPartBlockEntity.class);
                helper.assertValueEqual(100, helper.getBlockEntity(corePos, PrismarineCrystalBlockEntity.class).getPower(), "core received power");
                helper.assertFalse(top.feedsTarget(), "the top end has no input to feed");
                helper.assertTrue(top.getLaserDistances().getInt(Direction.UP) > 0, "the beam still reaches the junction");
                helper.assertValueEqual(0, junction(helper, junctionPos).getPower(), "junction without a bottom input");
                helper.assertValueEqual(0, helper.getBlockEntity(downstreamPos, PrismarineLaserRelayBlockEntity.class).getPower(), "relay behind the junction");
                helper.assertValueEqual(100, helper.getBlockEntity(bottomRelayPos, PrismarineLaserRelayBlockEntity.class).getPower(), "bottom relay keeps the whole output");
                junction(helper, junctionPos).setConnection(Direction.DOWN, LaserJunctionBlock.ConnectionType.INPUT);
            });

            helper.runAfterDelay(100, () -> {
                helper.assertValueEqual(50, junction(helper, junctionPos).getPower(), "junction once it accepts the beam");
                helper.assertValueEqual(50, helper.getBlockEntity(downstreamPos, PrismarineLaserRelayBlockEntity.class).getPower(), "relay behind the junction once it accepts");
                helper.assertValueEqual(50, helper.getBlockEntity(bottomRelayPos, PrismarineLaserRelayBlockEntity.class).getPower(), "bottom relay once the output splits");
                helper.succeed();
            });
        });
    }

    private static void placeCrystal(GameTestHelper helper, BlockPos corePos) {
        BlockPos topPos = corePos.above(2);
        for (int i = 0; i < 6; i++) {
            BlockPos pos = topPos.below(i);
            if (i == 2) {
                helper.setBlock(pos, NTBlocks.PRISMARINE_CRYSTAL.get().defaultBlockState());
            } else {
                helper.setBlock(pos, NTBlocks.PRISMARINE_CRYSTAL_PART.get().defaultBlockState()
                        .setValue(PrismarineCrystalPartBlock.INDEX, i));
            }
        }
    }

    private static final int FE_BUFFER = 1_000_000;
    private static final int AP_PER_TICK = 150;

    private static void registerEnergyBridge(NTTestRegistrar r) {

        r.add("power/energy_converter_accepts_fe_and_converts_it", 120, helper -> {
            BlockPos converterPos = new BlockPos(2, 1, 4);
            BlockPos mixerPos = new BlockPos(5, 1, 4);
            helper.setBlock(converterPos, NTBlocks.ENERGY_CONVERTER.get().defaultBlockState());
            helper.setBlock(mixerPos, NTBlocks.MIXER.get().defaultBlockState());

            EnergyHandler handler = energyAt(helper, converterPos);
            if (handler == null) {
                helper.fail("Energy Converter should expose the energy capability");
                return;
            }

            int accepted;
            try (Transaction tx = Transaction.openRoot()) {
                accepted = handler.insert(FE_BUFFER, tx);
                helper.assertValueEqual(0, handler.extract(100, tx), "converter refuses to give FE back");
                tx.commit();
            }
            helper.assertValueEqual(FE_BUFFER, accepted, "FE accepted by converter");
            helper.assertValueEqual(FE_BUFFER, handler.getAmountAsInt(), "FE buffered by converter");

            helper.runAfterDelay(60, () -> {
                helper.assertTrue(handler.getAmountAsInt() < FE_BUFFER, "converter should drain its FE buffer");
                helper.assertValueEqual(AP_PER_TICK, mixer(helper, mixerPos).getPower(), "converted power reaching the mixer");
                helper.succeed();
            });
        });

        r.add("power/energy_converter_rate_caps_output_and_spends_fe_per_ap", 120, helper -> {
            BlockPos converterPos = new BlockPos(2, 1, 4);
            BlockPos mixerPos = new BlockPos(5, 1, 4);
            helper.setBlock(converterPos, NTBlocks.ENERGY_CONVERTER.get().defaultBlockState());
            helper.setBlock(mixerPos, NTBlocks.MIXER.get().defaultBlockState());
            EnergyConverterBlockEntity converter = helper.getBlockEntity(converterPos, EnergyConverterBlockEntity.class);
            helper.assertValueEqual(NTConfig.energyConverterBaseAp, converter.getRate(), "a new converter runs at the base max rate");
            converter.setRate(NTConfig.energyConverterBaseAp + 50);
            helper.assertValueEqual(NTConfig.energyConverterBaseAp, converter.getRate(), "the rate is capped at the base max");
            converter.setRate(25);
            helper.assertValueEqual(25, converter.getRate(), "the rate takes a lower setting");

            try (Transaction tx = Transaction.openRoot()) {
                converter.getFeBuffer().insert(FE_BUFFER, tx);
                tx.commit();
            }

            int[] before = new int[1];
            helper.runAfterDelay(40, () -> before[0] = converter.getFeStored());
            helper.runAfterDelay(50, () -> {
                helper.assertValueEqual(25, converter.getSending(), "the converter sends the set rate");
                helper.assertValueEqual(25, mixer(helper, mixerPos).getPower(), "the mixer receives the set rate");
                helper.assertValueEqual(10 * 25 * NTConfig.energyConverterFePerAp, before[0] - converter.getFeStored(),
                        "ten ticks at 25 AP spend energyConverterFePerAp FE for each AP");
                converter.setRate(0);
            });
            helper.runAfterDelay(60, () -> {
                helper.assertValueEqual(0, converter.getSending(), "a rate of 0 stops the beam");
                int stored = converter.getFeStored();
                helper.runAfterDelay(5, () -> {
                    helper.assertValueEqual(stored, converter.getFeStored(), "a stopped converter keeps its FE");
                    helper.succeed();
                });
            });
        });
    }

    private static EnergyHandler energyAt(GameTestHelper helper, BlockPos pos) {
        BlockPos absolute = helper.absolutePos(pos);
        return helper.getLevel().getCapability(Capabilities.Energy.BLOCK, absolute, null);
    }
}
