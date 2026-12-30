package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blockentities.EnergyConverterBlockEntity;
import com.breakinblocks.nautec.content.conduits.ConduitChannel;
import com.breakinblocks.nautec.content.conduits.ConduitTapBlock;
import com.breakinblocks.nautec.content.conduits.ConduitTapBlockEntity;
import com.breakinblocks.nautec.content.conduits.ConduitWrenching;
import com.breakinblocks.nautec.content.conduits.CurrentConduitBlock;
import com.breakinblocks.nautec.content.conduits.FlowMode;
import com.breakinblocks.nautec.content.conduits.TapArm;
import com.breakinblocks.nautec.content.conduits.TapFace;
import com.breakinblocks.nautec.content.conduits.TapFilter;
import net.minecraft.resources.ResourceKey;
import com.breakinblocks.nautec.content.bacteria.SimpleCollapsedStats;
import com.breakinblocks.nautec.api.bacteria.BacteriaInstance;
import com.breakinblocks.nautec.api.bacteria.Bacteria;
import com.breakinblocks.nautec.content.conduits.TapSide;
import com.breakinblocks.nautec.content.items.ConfigurationCardItem;
import com.breakinblocks.nautec.content.items.MachineSettings;
import net.minecraft.server.level.ServerPlayer;
import com.breakinblocks.nautec.network.ConduitTapEditPayload;
import com.breakinblocks.nautec.registries.NTBacterias;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ConduitTests {
    private static final int Y = 1;

    public static void register(NTTestRegistrar r) {
        r.add("conduit/wrench_swaps_conduit_and_tap", 10, helper -> {
            ServerLevel level = helper.getLevel();
            line(helper, 2, 6);
            BlockPos middle = helper.absolutePos(new BlockPos(4, Y, 4));
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            if (!ConduitWrenching.convert(level, middle, level.getBlockState(middle), player)) {
                helper.fail("Converting a conduit failed");
                return;
            }
            BlockState tapState = level.getBlockState(middle);
            helper.assertTrue(tapState.getBlock() instanceof ConduitTapBlock, "the conduit became a tap");
            helper.assertValueEqual(TapArm.CONDUIT, tapState.getValue(ConduitTapBlock.ARMS[Direction.WEST.ordinal()]), "west arm after the swap");
            helper.assertValueEqual(TapArm.CONDUIT, tapState.getValue(ConduitTapBlock.ARMS[Direction.EAST.ordinal()]), "east arm after the swap");
            ConduitTapBlockEntity tap = (ConduitTapBlockEntity) level.getBlockEntity(middle);
            tap.getItemStackHandler().setStackInSlot(ConduitTapBlockEntity.UPGRADE_SLOT, new ItemStack(NTItems.EDDY_UPGRADE.get()));
            ConduitWrenching.revert(level, middle, tapState, tap, player);
            helper.assertTrue(level.getBlockState(middle).getBlock() instanceof CurrentConduitBlock, "the tap became a conduit again");
            helper.assertValueEqual(1, player.getInventory().countItem(NTItems.EDDY_UPGRADE.get()), "upgrades given back");
            helper.succeed();
        });

        r.add("conduit/payload_rejects_minimums_without_a_colony", 5, helper -> {
            line(helper, 3, 5);
            ConduitTapBlockEntity tap = tap(helper, 4);
            TapFace face = tap.face(Direction.WEST);
            RegistryAccess registries = helper.getLevel().registryAccess();
            tap.getItemStackHandler().setStackInSlot(ConduitTapBlockEntity.FILTER_SLOT, new ItemStack(NTItems.FILTER.get()));
            TapFilter filter = face.filter(TapSide.INPUT);
            filter.setItem(0, new ItemStack(Items.COBBLESTONE));
            filter.setItem(1, statDish(helper, NTBacterias.LITHOPHILES, 1.0f, 0.5f, 1.0f, 12000, true));
            helper.assertFalse(ConduitTapEditPayload.apply(tap, face,
                    ConduitTapEditPayload.value(0, Direction.WEST, ConduitTapEditPayload.COMPONENTS, 0, TapFilter.MATCH_AT_LEAST), registries),
                    "a plain item was set to match minimum stats");
            helper.assertFalse(ConduitTapEditPayload.apply(tap, face,
                    ConduitTapEditPayload.value(0, Direction.WEST, ConduitTapEditPayload.FLOOR, TapFilter.STATS + TapFilter.GROWTH,
                            Float.floatToIntBits(2.0f)), registries),
                    "a minimum was set on a slot matching by strain");
            helper.assertTrue(ConduitTapEditPayload.apply(tap, face,
                    ConduitTapEditPayload.value(0, Direction.WEST, ConduitTapEditPayload.COMPONENTS, 1, TapFilter.MATCH_AT_LEAST), registries),
                    "a colony dish switches to minimum stats");
            helper.assertTrue(ConduitTapEditPayload.apply(tap, face,
                    ConduitTapEditPayload.value(0, Direction.WEST, ConduitTapEditPayload.FLOOR, TapFilter.STATS + TapFilter.GROWTH,
                            Float.floatToIntBits(Float.NaN)), registries),
                    "a minimum edit on a minimum stats slot is accepted");
            helper.assertValueEqual(0.0f, filter.floor(1, TapFilter.GROWTH), "a NaN minimum is stored as zero");
            helper.assertTrue(ConduitTapEditPayload.apply(tap, face,
                    ConduitTapEditPayload.value(0, Direction.WEST, ConduitTapEditPayload.FLOOR, TapFilter.STATS + TapFilter.GROWTH,
                            Float.floatToIntBits(1.0e9f)), registries),
                    "an oversized minimum edit is accepted");
            helper.assertValueEqual(TapFilter.statCap(TapFilter.GROWTH), filter.floor(1, TapFilter.GROWTH), "a minimum is capped at the stat cap");
            helper.succeed();
        });

        r.add("conduit/output_filter_limits_what_enters_a_block", 120, helper -> {
            ChestBlockEntity[] chests = chestLine(helper);
            ConduitTapBlockEntity source = tap(helper, 1);
            ConduitTapBlockEntity target = tap(helper, 7);
            target.getItemStackHandler().setStackInSlot(ConduitTapBlockEntity.FILTER_SLOT, new ItemStack(NTItems.FILTER.get()));
            TapFilter output = target.face(Direction.EAST).filter(TapSide.OUTPUT);
            output.setWhitelist(false);
            output.setItem(0, new ItemStack(Items.DIRT));
            target.configChanged();
            setMode(source, Direction.WEST, ConduitChannel.ITEMS, FlowMode.EXTRACT);
            chests[0].setItem(0, new ItemStack(Items.DIRT, 16));
            chests[0].setItem(1, new ItemStack(Items.COBBLESTONE, 16));
            helper.succeedWhen(() -> {
                helper.assertTrue(count(chests[1], Items.COBBLESTONE) >= 8, "cobblestone passed the output filter");
                helper.assertValueEqual(0, count(chests[1], Items.DIRT), "dirt that got past the output blacklist");
                helper.assertTrue(count(chests[0], Items.DIRT) == 16, "the source input took dirt it had nowhere to send");
            });
        });

        r.add("conduit/card_moves_upgrades_from_the_inventory", 5, helper -> {
            line(helper, 2, 6);
            ConduitTapBlockEntity source = tap(helper, 2);
            ConduitTapBlockEntity target = tap(helper, 6);
            source.getItemStackHandler().setStackInSlot(ConduitTapBlockEntity.UPGRADE_SLOT, new ItemStack(NTItems.EDDY_UPGRADE.get()));
            source.getItemStackHandler().setStackInSlot(ConduitTapBlockEntity.FILTER_SLOT, new ItemStack(NTItems.FILTER.get()));
            setMode(source, Direction.NORTH, ConduitChannel.ITEMS, FlowMode.EXTRACT);
            target.getItemStackHandler().setStackInSlot(ConduitTapBlockEntity.UPGRADE_SLOT, new ItemStack(NTItems.SURGE_UPGRADE.get()));
            MachineSettings card = ConfigurationCardItem.copy(source, helper.getLevel());
            helper.assertTrue(card != null, "a tap has settings to copy");
            ServerPlayer player = serverPlayer(helper, "TapPaster");

            helper.assertValueEqual(2, ConfigurationCardItem.missingUpgrades(card, target, player).size(), "missing upgrade and filter");
            helper.assertTrue(!ConfigurationCardItem.paste(card, target, player), "nothing pastes while the items are missing");
            helper.assertValueEqual(FlowMode.INSERT, target.face(Direction.NORTH).mode(ConduitChannel.ITEMS), "faces untouched by a refused paste");
            helper.assertTrue(target.getItemStackHandler().getStackInSlot(ConduitTapBlockEntity.UPGRADE_SLOT).is(NTItems.SURGE_UPGRADE.get()), "upgrade untouched by a refused paste");

            player.getInventory().add(new ItemStack(NTItems.EDDY_UPGRADE.get()));
            player.getInventory().add(new ItemStack(NTItems.FILTER.get()));
            helper.assertTrue(ConfigurationCardItem.missingUpgrades(card, target, player).isEmpty(), "nothing missing once carried");
            helper.assertTrue(ConfigurationCardItem.paste(card, target, player), "the paste goes through");
            helper.assertTrue(target.getItemStackHandler().getStackInSlot(ConduitTapBlockEntity.UPGRADE_SLOT).is(NTItems.EDDY_UPGRADE.get()), "upgrade moved in");
            helper.assertTrue(target.getItemStackHandler().getStackInSlot(ConduitTapBlockEntity.FILTER_SLOT).is(NTItems.FILTER.get()), "filter moved in");
            helper.assertTrue(target.hasFilterUpgrade(), "the tap reads its new filter");
            helper.assertValueEqual(FlowMode.EXTRACT, target.face(Direction.NORTH).mode(ConduitChannel.ITEMS), "faces pasted");
            helper.assertValueEqual(0, player.getInventory().countItem(NTItems.EDDY_UPGRADE.get()), "upgrade taken from the inventory");
            helper.assertValueEqual(0, player.getInventory().countItem(NTItems.FILTER.get()), "filter taken from the inventory");
            helper.assertValueEqual(1, player.getInventory().countItem(NTItems.SURGE_UPGRADE.get()), "the replaced upgrade is handed back");
            helper.assertTrue(source.getItemStackHandler().getStackInSlot(ConduitTapBlockEntity.UPGRADE_SLOT).is(NTItems.EDDY_UPGRADE.get()), "the source keeps its upgrade");
            helper.succeed();
        });

        r.add("conduit/energy_moves_within_the_rate", 60, helper -> {
            ServerLevel level = helper.getLevel();
            line(helper, 1, 7);
            BlockPos generator = helper.absolutePos(new BlockPos(0, Y, 4));
            BlockPos converter = helper.absolutePos(new BlockPos(8, Y, 4));
            level.setBlock(generator, NTBlocks.CREATIVE_ENERGY_SOURCE.get().defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(converter, NTBlocks.ENERGY_CONVERTER.get().defaultBlockState(), Block.UPDATE_ALL);
            ConduitTapBlockEntity source = tap(helper, 1);
            tap(helper, 7);
            long[] before = new long[1];
            helper.runAfterDelay(2, () -> {
                before[0] = ((EnergyConverterBlockEntity) level.getBlockEntity(converter)).getFeBuffer().getAmountAsLong();
                setMode(source, Direction.WEST, ConduitChannel.ENERGY, FlowMode.EXTRACT);
            });
            helper.runAfterDelay(5, () -> {
                long gained = ((EnergyConverterBlockEntity) level.getBlockEntity(converter)).getFeBuffer().getAmountAsLong() - before[0];
                helper.assertTrue(gained > 0, "the converter received FE through the network");
                helper.assertTrue(gained <= 4L * source.rates().energyRate(), "FE moved in 3 ticks stayed within the base rate, got " + gained);
                helper.succeed();
            });
        });
    }

    private static void line(GameTestHelper helper, int fromX, int toX) {
        ServerLevel level = helper.getLevel();
        for (int x = fromX; x <= toX; x++) {
            level.setBlock(helper.absolutePos(new BlockPos(x, Y, 4)), NTBlocks.CURRENT_CONDUIT.get().defaultBlockState(), Block.UPDATE_ALL);
        }
        for (int x = fromX; x <= toX; x++) {
            BlockPos pos = helper.absolutePos(new BlockPos(x, Y, 4));
            level.setBlock(pos, CurrentConduitBlock.refresh(level, pos, level.getBlockState(pos)), Block.UPDATE_ALL);
        }
    }

    private static BlockPos tapAt(GameTestHelper helper, int x) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(x, Y, 4));
        if (!(level.getBlockState(pos).getBlock() instanceof ConduitTapBlock)) {
            ConduitWrenching.convert(level, pos, level.getBlockState(pos), null);
        }
        return pos;
    }

    private static ServerPlayer serverPlayer(GameTestHelper helper, String name) {
        ServerPlayer player = TestPlayers.connected(helper.getLevel(), name);
        player.getAbilities().instabuild = false;
        return player;
    }

    private static ConduitTapBlockEntity tap(GameTestHelper helper, int x) {
        return (ConduitTapBlockEntity) helper.getLevel().getBlockEntity(tapAt(helper, x));
    }

    private static ChestBlockEntity chest(GameTestHelper helper, int x, int z) {
        BlockPos pos = helper.absolutePos(new BlockPos(x, Y, z));
        helper.getLevel().setBlock(pos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
        return (ChestBlockEntity) helper.getLevel().getBlockEntity(pos);
    }

    private static ChestBlockEntity[] chestLine(GameTestHelper helper) {
        ChestBlockEntity left = chest(helper, 0, 4);
        ChestBlockEntity right = chest(helper, 8, 4);
        line(helper, 1, 7);
        tapAt(helper, 1);
        tapAt(helper, 7);
        return new ChestBlockEntity[]{left, right};
    }

    private static void setMode(ConduitTapBlockEntity tap, Direction face, ConduitChannel channel, FlowMode mode) {
        tap.face(face).setMode(channel, mode);
        tap.configChanged();
    }

    private static int count(ChestBlockEntity chest, Item item) {
        int total = 0;
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            ItemStack stack = chest.getItem(slot);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private ConduitTests() {
    }

    private static ItemStack statDish(GameTestHelper helper, ResourceKey<Bacteria> key, float growth, float resistance, float production,
                                      int lifespan, boolean analyzed) {
        BacteriaInstance rolled = DishPortTests.colony(helper, key, 400);
        SimpleCollapsedStats base = (SimpleCollapsedStats) rolled.getStats();
        SimpleCollapsedStats stats = new SimpleCollapsedStats(base.baseStats(), growth, resistance, production, lifespan, base.color());
        return DishPortTests.dish(new BacteriaInstance(key, 400, stats, analyzed, 0));
    }
}
