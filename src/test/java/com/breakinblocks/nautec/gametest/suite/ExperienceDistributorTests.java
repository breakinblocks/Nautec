package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.content.blockentities.ConfinedSpawnerBlockEntity;
import com.breakinblocks.nautec.content.distributor.DistributorLinking;
import com.breakinblocks.nautec.content.distributor.LinkHost;
import com.breakinblocks.nautec.content.experience.EnchantingSupply;
import com.breakinblocks.nautec.content.experience.ExperienceDistributorBlock;
import com.breakinblocks.nautec.content.experience.ExperienceDistributorBlockEntity;
import com.breakinblocks.nautec.content.experience.ExperienceMath;
import com.breakinblocks.nautec.content.experience.ExperiencePoolView;
import com.breakinblocks.nautec.content.reservoir.DeepSeaReservoirBlockEntity;
import com.breakinblocks.nautec.content.reservoir.DeepSeaReservoirItem;
import com.breakinblocks.nautec.content.reservoir.ReservoirFluid;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import com.breakinblocks.nautec.utils.NumberText;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public final class ExperienceDistributorTests {
    private static final BlockPos DISTRIBUTOR = new BlockPos(1, 1, 1);
    private static final BlockPos NEIGHBOUR = new BlockPos(1, 1, 2);
    private static final BlockPos SPAWNER = new BlockPos(7, 1, 7);
    private static final BlockPos TABLE = new BlockPos(7, 1, 1);
    private static final BlockPos BASE = new BlockPos(4, 1, 4);
    private static final BlockPos CORE = BASE.above();
    private static final BlockPos PART = new BlockPos(3, 1, 3);

    private ExperienceDistributorTests() {
    }

    private static long ratio() {
        return NTConfig.experienceDistributorMbPerPoint;
    }

    private static ExperienceDistributorBlockEntity distributor(GameTestHelper helper) {
        helper.setBlock(DISTRIBUTOR, NTBlocks.EXPERIENCE_DISTRIBUTOR.get());
        return helper.getBlockEntity(DISTRIBUTOR, ExperienceDistributorBlockEntity.class);
    }

    private static ConfinedSpawnerBlockEntity spawner(GameTestHelper helper, BlockPos pos, int millibuckets) {
        helper.setBlock(pos, NTBlocks.CONFINED_SPAWNER.get());
        ConfinedSpawnerBlockEntity spawner = helper.getBlockEntity(pos, ConfinedSpawnerBlockEntity.class);
        if (millibuckets > 0) {
            spawner.getFluidTank().fill(new FluidStack(ConfinedSpawnerBlockEntity.experienceFluid(), millibuckets));
        }
        return spawner;
    }

    private static DeepSeaReservoirBlockEntity reservoir(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(NTBlocks.DEEP_SEA_RESERVOIR.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos clicked = helper.absolutePos(BASE);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(clicked), Direction.UP, clicked, false);
        InteractionResult result = ((DeepSeaReservoirItem) stack.getItem())
                .place(new BlockPlaceContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, stack, hit));
        helper.assertTrue(result.consumesAction(), "placing the reservoir works, got " + result);
        return helper.getBlockEntity(CORE, DeepSeaReservoirBlockEntity.class);
    }

    private static Player player(GameTestHelper helper, int level) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.experienceLevel = level;
        player.experienceProgress = 0;
        return player;
    }

    private static void link(GameTestHelper helper, ExperienceDistributorBlockEntity distributor, BlockPos relative) {
        helper.assertValueEqual(distributor.toggle(helper.absolutePos(relative), Direction.NORTH), LinkHost.LinkResult.LINKED, "link " + relative);
    }

    private static void use(ServerPlayer player, ServerLevel level, ItemStack stack, BlockPos pos) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND, hit);
    }

    private static ServerPlayer enchanter(GameTestHelper helper, String name, long points) {
        ServerPlayer player = TestPlayers.connected(helper.getLevel(), name);
        player.getAbilities().instabuild = false;
        ExperienceMath.set(player, points);
        return player;
    }

    private static EnchantmentMenu openTable(GameTestHelper helper, ServerPlayer player) {
        EnchantmentMenu menu = new EnchantmentMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(TABLE)));
        player.containerMenu = menu;
        return menu;
    }

    public static void register(NTTestRegistrar r) {
        r.add("experience_distributor/level_maths_matches_vanilla", 20, helper -> {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            for (int level = 0; level < 400; level++) {
                player.experienceLevel = level;
                long span = ExperienceMath.pointsAtLevel(level + 1) - ExperienceMath.pointsAtLevel(level);
                helper.assertValueEqual((long) player.getXpNeededForNextLevel(), span, "points from level " + level);
                helper.assertValueEqual(player.getXpNeededForNextLevel(), ExperienceMath.pointsToNext(level), "span at level " + level);
                helper.assertValueEqual((long) level, ExperienceMath.levelFor(ExperienceMath.pointsAtLevel(level)), "level at its first point");
                if (level > 0) {
                    helper.assertValueEqual((long) level - 1, ExperienceMath.levelFor(ExperienceMath.pointsAtLevel(level) - 1), "level one point short");
                }
            }
            long huge = Long.MAX_VALUE / 20;
            long level = ExperienceMath.levelFor(huge);
            helper.assertTrue(ExperienceMath.pointsAtLevel(level) <= huge && ExperienceMath.pointsAtLevel(level + 1) > huge,
                    "the level for a full long of fluid brackets it, got " + level);
            helper.succeed();
        });

        r.add("experience_distributor/large_numbers_compact", 20, helper -> {
            helper.assertValueEqual("999", NumberText.compact(999), "below a thousand");
            helper.assertValueEqual("1.5k", NumberText.compact(1_500), "thousands");
            helper.assertValueEqual("2.1B", NumberText.compact(2_147_483_647L), "billions");
            helper.assertValueEqual("3.2Qa", NumberText.compact(3_200_000_000_000_000L), "quadrillions");
            helper.assertValueEqual("9.2Qi", NumberText.compact(Long.MAX_VALUE), "the largest long");
            helper.assertValueEqual("240,273", NumberText.full(240_273), "full digits");
            helper.succeed();
        });

        r.add("experience_distributor/links_only_blocks_with_a_tank", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            spawner(helper, SPAWNER, 0);
            helper.setBlock(NEIGHBOUR, Blocks.STONE);
            BlockPos tank = helper.absolutePos(SPAWNER);
            helper.assertValueEqual(distributor.toggle(helper.absolutePos(NEIGHBOUR), Direction.UP), LinkHost.LinkResult.INVALID, "stone has no tank");
            helper.assertValueEqual(distributor.toggle(helper.absolutePos(DISTRIBUTOR), Direction.UP), LinkHost.LinkResult.SELF, "itself");
            helper.assertValueEqual(distributor.toggle(tank.east(NTConfig.experienceDistributorRange + 8), Direction.UP), LinkHost.LinkResult.TOO_FAR,
                    "out of range");
            helper.assertValueEqual(distributor.toggle(tank, Direction.UP), LinkHost.LinkResult.LINKED, "a tank links");
            helper.assertValueEqual(1, distributor.getLinks().size(), "one link");
            helper.assertValueEqual(distributor.toggle(tank, Direction.DOWN), LinkHost.LinkResult.UNLINKED, "the same block unlinks");
            helper.assertValueEqual(0, distributor.getLinks().size(), "no links");
            helper.succeed();
        });

        r.add("experience_distributor/retrieve_gives_levels_from_a_tank", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            int filled = (int) (800 * ratio());
            ConfinedSpawnerBlockEntity spawner = spawner(helper, SPAWNER, filled);
            int held = spawner.getFluidTank().getFluidAmount();
            helper.assertTrue(held > 0, "the spawner tank holds experience");
            link(helper, distributor, SPAWNER);
            Player player = player(helper, 0);
            helper.assertValueEqual(55L, distributor.apply(player, ExperienceMath.RETRIEVE, 5), "points for five levels");
            helper.assertValueEqual(5, player.experienceLevel, "five levels gained");
            helper.assertValueEqual((int) (held - 55 * ratio()), spawner.getFluidTank().getFluidAmount(), "fluid used");
            distributor.apply(player, ExperienceMath.RETRIEVE_ALL, 0);
            helper.assertValueEqual(held / ratio(), ExperienceMath.pointsOf(player), "everything retrieved");
            helper.assertTrue(spawner.getFluidTank().getFluidAmount() < ratio(), "less than one point left behind");
            helper.assertValueEqual(0L, distributor.apply(player, ExperienceMath.RETRIEVE, 1), "nothing left to give");
            helper.succeed();
        });

        r.add("experience_distributor/keeps_the_part_of_a_point", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            int filled = (int) (ratio() + ratio() / 2);
            ConfinedSpawnerBlockEntity spawner = spawner(helper, SPAWNER, filled);
            link(helper, distributor, SPAWNER);
            Player player = player(helper, 0);
            helper.assertValueEqual(1L, distributor.apply(player, ExperienceMath.RETRIEVE_ALL, 0), "one whole point");
            helper.assertValueEqual((int) (ratio() / 2), spawner.getFluidTank().getFluidAmount(), "the half point stays in the tank");
            helper.succeed();
        });

        r.add("experience_distributor/store_fills_a_reservoir", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            DeepSeaReservoirBlockEntity reservoir = reservoir(helper);
            link(helper, distributor, PART);
            Player player = player(helper, 30);
            long before = ExperienceMath.pointsOf(player);
            long moved = -distributor.apply(player, ExperienceMath.STORE, 10);
            helper.assertValueEqual(20, player.experienceLevel, "ten levels stored");
            helper.assertValueEqual(before - ExperienceMath.pointsAtLevel(20), moved, "points stored");
            helper.assertValueEqual(moved * ratio(), reservoir.tank().amount(), "fluid in the reservoir");
            helper.assertTrue(ExperienceDistributorBlockEntity.isExperience(reservoir.tank().resource()), "it is liquid experience");
            helper.assertTrue(reservoir.tank().resource().getFluid() == ConfinedSpawnerBlockEntity.experienceFluid(), "the pack's experience fluid");
            distributor.apply(player, ExperienceMath.STORE_ALL, 0);
            helper.assertValueEqual(0L, ExperienceMath.pointsOf(player), "nothing left on the player");
            helper.assertValueEqual(before * ratio(), reservoir.tank().amount(), "all of it stored");
            helper.succeed();
        });

        r.add("experience_distributor/store_passes_over_an_extract_only_tank", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            ConfinedSpawnerBlockEntity spawner = spawner(helper, SPAWNER, 0);
            DeepSeaReservoirBlockEntity reservoir = reservoir(helper);
            link(helper, distributor, SPAWNER);
            link(helper, distributor, PART);
            Player player = player(helper, 10);
            long before = ExperienceMath.pointsOf(player);
            distributor.apply(player, ExperienceMath.STORE_ALL, 0);
            helper.assertValueEqual(0, spawner.getFluidTank().getFluidAmount(), "the spawner takes nothing");
            helper.assertValueEqual(before * ratio(), reservoir.tank().amount(), "the reservoir takes it all");
            helper.succeed();
        });

        r.add("experience_distributor/set_level_moves_either_way", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            DeepSeaReservoirBlockEntity reservoir = reservoir(helper);
            link(helper, distributor, PART);
            Player player = player(helper, 40);
            player.experienceProgress = 0.5F;
            distributor.apply(player, ExperienceMath.SET_LEVEL, 30);
            helper.assertValueEqual(ExperienceMath.pointsAtLevel(30), ExperienceMath.pointsOf(player), "down to level 30 exactly");
            distributor.apply(player, ExperienceMath.SET_LEVEL, 35);
            helper.assertValueEqual(ExperienceMath.pointsAtLevel(35), ExperienceMath.pointsOf(player), "back up to level 35");
            helper.assertTrue(reservoir.tank().amount() > 0, "the rest is still stored");
            helper.succeed();
        });

        r.add("experience_distributor/partial_retrieve_takes_what_there_is", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            spawner(helper, SPAWNER, (int) (40 * ratio()));
            link(helper, distributor, SPAWNER);
            Player player = player(helper, 0);
            distributor.apply(player, ExperienceMath.RETRIEVE, 10);
            helper.assertValueEqual(40L, ExperienceMath.pointsOf(player), "the forty points on hand, short of ten levels");
            helper.succeed();
        });

        r.add("experience_distributor/sums_and_caps_past_the_int_limit", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            DeepSeaReservoirBlockEntity reservoir = reservoir(helper);
            long stored = 400_000_000_000L;
            reservoir.tank().load(new ReservoirFluid(FluidResource.of(ConfinedSpawnerBlockEntity.experienceFluid()), stored));
            link(helper, distributor, PART);
            ExperiencePoolView view = distributor.snapshot(helper.getLevel());
            helper.assertValueEqual(stored, view.stored(), "the pool is summed as a long");
            helper.assertValueEqual(stored / ratio(), view.storedPoints(), "points in the pool");
            helper.assertTrue(view.room() > Integer.MAX_VALUE, "room is a long too");
            Player player = player(helper, 0);
            distributor.apply(player, ExperienceMath.RETRIEVE_ALL, 0);
            helper.assertValueEqual(ExperienceMath.MAX_POINTS, ExperienceMath.pointsOf(player), "the player stops at the point cap");
            helper.assertValueEqual(21863, player.experienceLevel, "which is level 21863");
            helper.assertValueEqual(stored - ExperienceMath.MAX_POINTS * ratio(), reservoir.tank().amount(), "the rest stays stored");
            helper.succeed();
        });

        r.add("experience_distributor/links_a_neighbouring_tank_when_placed", 20, helper -> {
            spawner(helper, NEIGHBOUR, (int) (10 * ratio()));
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            distributor.linkNeighbours();
            helper.assertValueEqual(1, distributor.getLinks().size(), "the tank beside it is linked");
            helper.assertValueEqual(helper.absolutePos(NEIGHBOUR), distributor.getLinks().getFirst().pos(), "linked position");
            distributor.linkNeighbours();
            helper.assertValueEqual(1, distributor.getLinks().size(), "it is not linked twice");
            helper.succeed();
        });

        r.add("experience_distributor/reports_a_removed_tank", 20, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            spawner(helper, SPAWNER, (int) (10 * ratio()));
            link(helper, distributor, SPAWNER);
            helper.assertValueEqual(ExperiencePoolView.ONLINE, distributor.snapshot(helper.getLevel()).state(0), "online while the tank is there");
            helper.setBlock(SPAWNER, Blocks.AIR);
            ExperiencePoolView view = distributor.snapshot(helper.getLevel());
            helper.assertValueEqual(ExperiencePoolView.MISSING, view.state(0), "missing once it is gone");
            helper.assertValueEqual(0L, view.stored(), "nothing stored");
            Player player = player(helper, 5);
            helper.assertValueEqual(0L, distributor.apply(player, ExperienceMath.STORE_ALL, 0), "nowhere to store");
            helper.assertValueEqual(5, player.experienceLevel, "the player keeps their levels");
            helper.succeed();
        });

        r.add("experience_distributor/links_with_a_wrench_only", 40, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            spawner(helper, SPAWNER, 0);
            helper.runAfterDelay(1, () -> {
                ServerLevel level = helper.getLevel();
                ServerPlayer player = TestPlayers.connected(level, "TankLinker");
                BlockPos host = helper.absolutePos(DISTRIBUTOR);
                BlockPos tank = helper.absolutePos(SPAWNER);
                player.setShiftKeyDown(true);
                ItemStack stick = new ItemStack(Items.STICK);
                player.setItemInHand(InteractionHand.MAIN_HAND, stick);
                use(player, level, stick, host);
                helper.assertTrue(DistributorLinking.pending(player) == null, "sneaking without a wrench does not start linking");
                player.setShiftKeyDown(false);
                ItemStack wrench = new ItemStack(NTItems.AQUARINE_WRENCH.get());
                player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
                use(player, level, wrench, host);
                helper.assertTrue(DistributorLinking.pending(player) != null, "a wrench starts linking");
                use(player, level, wrench, tank);
                helper.assertValueEqual(1, distributor.getLinks().size(), "the wrench links the tank");
                use(player, level, wrench, tank);
                helper.assertValueEqual(0, distributor.getLinks().size(), "the wrench unlinks it again");
                use(player, level, wrench, tank);
                use(player, level, wrench, host);
                helper.assertTrue(DistributorLinking.pending(player) == null, "the wrench on the Distributor finishes linking");
                helper.assertValueEqual(1, distributor.getLinks().size(), "the link is kept");
                helper.succeed();
            });
        });

        r.add("experience_distributor/links_an_enchanting_table", 40, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            spawner(helper, SPAWNER, 4000);
            helper.setBlock(TABLE, Blocks.ENCHANTING_TABLE);
            helper.runAfterDelay(1, () -> {
                link(helper, distributor, SPAWNER);
                link(helper, distributor, TABLE);
                helper.assertTrue(distributor.getLinks().get(1).table(), "the table is stored as a table link");
                ExperiencePoolView view = distributor.snapshot(helper.getLevel());
                helper.assertValueEqual((int) view.state(1), (int) ExperiencePoolView.TABLE, "the table reports as a table");
                helper.assertValueEqual(view.stored(), 4000L, "the table adds no storage");
                helper.assertTrue(ExperienceDistributorBlockEntity.supplierFor(helper.getLevel(), helper.absolutePos(TABLE)) == distributor,
                        "the table finds its Distributor");
                helper.assertTrue(ExperienceDistributorBlockEntity.supplierFor(helper.getLevel(), helper.absolutePos(SPAWNER)) == null,
                        "a tank is not an enchanting supplier");
                helper.setBlock(TABLE, Blocks.AIR);
                helper.assertValueEqual((int) distributor.snapshot(helper.getLevel()).state(1), (int) ExperiencePoolView.MISSING, "a removed table is missing");
                helper.succeed();
            });
        });

        r.add("experience_distributor/pays_for_enchanting", 40, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            ConfinedSpawnerBlockEntity spawner = spawner(helper, SPAWNER, 16_000);
            helper.setBlock(TABLE, Blocks.ENCHANTING_TABLE);
            helper.runAfterDelay(1, () -> {
                link(helper, distributor, SPAWNER);
                link(helper, distributor, TABLE);
                ServerPlayer player = enchanter(helper, "Enchanter", ExperienceMath.pointsAtLevel(5) + 3);
                long own = ExperienceMath.pointsOf(player);
                EnchantmentMenu menu = openTable(helper, player);
                helper.assertTrue(EnchantingSupply.begin(player, menu), "a linked table starts a supply session");
                menu.costs[0] = 4;
                menu.costs[1] = 9;
                menu.costs[2] = 15;
                EnchantingSupply.supply(player);
                helper.assertValueEqual(player.experienceLevel, 15, "storage lifts the player to the level the enchant asks for");
                player.onEnchantmentPerformed(ItemStack.EMPTY, 3);
                helper.assertValueEqual(player.experienceLevel, 12, "the enchant takes its levels");
                EnchantingSupply.end(player);
                helper.assertValueEqual(ExperienceMath.pointsOf(player), own, "the player ends with the experience they started with");
                long cost = ExperienceMath.pointsAtLevel(15) - ExperienceMath.pointsAtLevel(12);
                helper.assertValueEqual(distributor.storedPoints(), 16_000L / ratio() - cost, "storage paid exactly the enchant");
                helper.assertValueEqual(distributor.held(), ExperienceMath.pointsAtLevel(12) - own, "levels an output-only tank cannot take back are held by the Distributor");
                long before = ExperienceMath.pointsOf(player);
                distributor.apply(player, ExperienceMath.RETRIEVE_ALL, 0);
                helper.assertValueEqual(ExperienceMath.pointsOf(player) - before, 16_000L / ratio() - cost, "held experience is retrieved with the rest");
                helper.assertValueEqual(distributor.held(), 0L, "retrieving empties what the Distributor held");
                helper.succeed();
            });
        });

        r.add("experience_distributor/repays_levels_the_player_spent", 40, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            ConfinedSpawnerBlockEntity spawner = spawner(helper, SPAWNER, 16_000);
            helper.setBlock(TABLE, Blocks.ENCHANTING_TABLE);
            helper.runAfterDelay(1, () -> {
                link(helper, distributor, SPAWNER);
                link(helper, distributor, TABLE);
                ServerPlayer player = enchanter(helper, "RichEnchanter", ExperienceMath.pointsAtLevel(40));
                long own = ExperienceMath.pointsOf(player);
                EnchantmentMenu menu = openTable(helper, player);
                helper.assertTrue(EnchantingSupply.begin(player, menu), "a linked table starts a supply session");
                menu.costs[2] = 30;
                EnchantingSupply.supply(player);
                helper.assertValueEqual(ExperienceMath.pointsOf(player), own, "a player already above the cost is lent nothing");
                helper.assertValueEqual(spawner.getFluidTank().getFluidAmount(), 16_000, "storage is untouched until the enchant");
                player.onEnchantmentPerformed(ItemStack.EMPTY, 3);
                EnchantingSupply.end(player);
                helper.assertValueEqual(ExperienceMath.pointsOf(player), own, "the spent levels are repaid");
                long cost = ExperienceMath.pointsAtLevel(40) - ExperienceMath.pointsAtLevel(37);
                helper.assertValueEqual((long) spawner.getFluidTank().getFluidAmount(), 16_000L - cost * ratio(), "storage paid for the enchant");
                helper.succeed();
            });
        });

        r.add("experience_distributor/lends_only_what_storage_covers", 40, helper -> {
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            ConfinedSpawnerBlockEntity spawner = spawner(helper, SPAWNER, 8000);
            helper.setBlock(TABLE, Blocks.ENCHANTING_TABLE);
            helper.setBlock(NEIGHBOUR, Blocks.ENCHANTING_TABLE);
            helper.runAfterDelay(1, () -> {
                link(helper, distributor, SPAWNER);
                link(helper, distributor, TABLE);
                ServerPlayer player = enchanter(helper, "PoorEnchanter", 0);
                EnchantmentMenu unlinked = new EnchantmentMenu(2, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(NEIGHBOUR)));
                helper.assertFalse(EnchantingSupply.begin(player, unlinked), "an unlinked table gets no supply session");
                EnchantmentMenu menu = openTable(helper, player);
                helper.assertTrue(EnchantingSupply.begin(player, menu), "a linked table starts a supply session");
                menu.costs[0] = 8;
                menu.costs[1] = 17;
                menu.costs[2] = 30;
                EnchantingSupply.supply(player);
                helper.assertValueEqual(player.experienceLevel, 17, "storage of 400 points reaches level 17 but not level 30");
                EnchantingSupply.end(player);
                helper.assertValueEqual(player.experienceLevel, 0, "unused levels go back to storage");
                helper.assertValueEqual(distributor.storedPoints(), 8000L / ratio(), "nothing was spent");
                helper.succeed();
            });
        });

        r.add("experience_distributor/tank_level_follows_linked_storage", 200, helper -> {
            helper.assertValueEqual(0, ExperienceDistributorBlockEntity.fillLevel(0, 16_000), "empty storage");
            helper.assertValueEqual(1, ExperienceDistributorBlockEntity.fillLevel(1, Long.MAX_VALUE), "a trace still shows");
            helper.assertValueEqual(5, ExperienceDistributorBlockEntity.fillLevel(8_000, 8_000), "half full");
            helper.assertValueEqual(9, ExperienceDistributorBlockEntity.fillLevel(16_000, 0), "full");
            helper.assertValueEqual(9, ExperienceDistributorBlockEntity.fillLevel(Long.MAX_VALUE, Long.MAX_VALUE / 100), "long amounts do not overflow");
            ExperienceDistributorBlockEntity distributor = distributor(helper);
            ConfinedSpawnerBlockEntity spawner = spawner(helper, SPAWNER, 0);
            int capacity = spawner.getFluidTank().getCapacity();
            spawner.getFluidTank().fill(new FluidStack(ConfinedSpawnerBlockEntity.experienceFluid(), capacity / 2));
            link(helper, distributor, SPAWNER);
            helper.assertValueEqual(0, helper.getBlockState(DISTRIBUTOR).getValue(ExperienceDistributorBlock.FILL), "empty when placed");
            helper.runAfterDelay(45, () -> {
                helper.assertValueEqual(5, helper.getBlockState(DISTRIBUTOR).getValue(ExperienceDistributorBlock.FILL), "half while the tank is half full");
                spawner.getFluidTank().drain(Integer.MAX_VALUE);
            });
            helper.runAfterDelay(90, () -> {
                helper.assertValueEqual(0, helper.getBlockState(DISTRIBUTOR).getValue(ExperienceDistributorBlock.FILL), "empty once it is drained");
                helper.succeed();
            });
        });
    }
}
