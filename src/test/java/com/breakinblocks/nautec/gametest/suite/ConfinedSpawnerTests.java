package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.world.entity.EntityTypes;
import net.neoforged.neoforge.fluids.FluidStack;
import com.breakinblocks.nautec.registries.NTFluids;
import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.capabilities.item.ItemStackHandler;
import com.breakinblocks.nautec.content.blockentities.ConfinedSpawnerBlockEntity;
import com.breakinblocks.nautec.content.items.SpawnerConfinementMatrixItem;
import com.breakinblocks.nautec.content.spawner.SpawnerFilterEntry;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class ConfinedSpawnerTests {
    private static final BlockPos SPAWNER = new BlockPos(4, 1, 4);
    private static final BlockPos SOURCE = new BlockPos(4, 1, 6);

    private ConfinedSpawnerTests() {
    }

    private static ConfinedSpawnerBlockEntity confinedChickens(GameTestHelper helper, int spawnCount, int delay) {
        helper.setBlock(SPAWNER, Blocks.SPAWNER.defaultBlockState());
        SpawnerBlockEntity spawner = helper.getBlockEntity(SPAWNER, SpawnerBlockEntity.class);
        spawner.setEntityId(EntityTypes.CHICKEN, helper.getLevel().getRandom());
        CompoundTag tag = spawner.saveWithoutMetadata(helper.getLevel().registryAccess());
        tag.putShort("SpawnCount", (short) spawnCount);
        tag.putShort("MinSpawnDelay", (short) delay);
        tag.putShort("MaxSpawnDelay", (short) delay);
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(Nautec.LOGGER)) {
            spawner.loadWithComponents(TagValueInput.create(reporter, helper.getLevel().registryAccess(), tag));
        }
        helper.assertTrue(SpawnerConfinementMatrixItem.confine(helper.getLevel(), helper.absolutePos(SPAWNER)), "matrix should confine a spawner");
        return helper.getBlockEntity(SPAWNER, ConfinedSpawnerBlockEntity.class);
    }

    private static void power(GameTestHelper helper) {
        BacteriaMachineTests.placeShieldedSource(helper, SOURCE, Direction.NORTH);
    }

    private static int count(ConfinedSpawnerBlockEntity spawner, Item item) {
        int total = 0;
        for (int slot = 0; slot < ConfinedSpawnerBlockEntity.SLOTS; slot++) {
            ItemStack stack = spawner.getItemStackHandler().getStackInSlot(slot);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static void register(NTTestRegistrar r) {
        r.add("confined_spawner/confine_and_release_round_trip", 40, helper -> {
            ConfinedSpawnerBlockEntity confined = confinedChickens(helper, 7, 30);
            helper.assertTrue(helper.getBlockState(SPAWNER).is(NTBlocks.CONFINED_SPAWNER.get()), "spawner should become a confined spawner");
            helper.assertValueEqual(7, confined.getSettings().spawnCount(), "spawn count read from the spawner");
            helper.assertValueEqual(30, confined.getSettings().minDelay(), "min delay read from the spawner");

            helper.assertTrue(SpawnerConfinementMatrixItem.release(helper.getLevel(), helper.absolutePos(SPAWNER), confined, null), "release should succeed");
            helper.assertTrue(helper.getBlockState(SPAWNER).is(Blocks.SPAWNER), "release should put the spawner back");
            SpawnerBlockEntity restored = helper.getBlockEntity(SPAWNER, SpawnerBlockEntity.class);
            CompoundTag tag = restored.saveWithoutMetadata(helper.getLevel().registryAccess());
            helper.assertValueEqual(7, (int) tag.getShortOr("SpawnCount", (short) 0), "spawn count survives the round trip");
            helper.assertValueEqual(30, (int) tag.getShortOr("MinSpawnDelay", (short) 0), "min delay survives the round trip");
            helper.assertValueEqual("minecraft:chicken",
                    tag.getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getStringOr("id", ""), "mob survives the round trip");

            AABB around = new AABB(helper.absolutePos(SPAWNER)).inflate(2);
            boolean matrixReturned = helper.getLevel().getEntitiesOfClass(ItemEntity.class, around).stream()
                    .anyMatch(item -> item.getItem().is(NTItems.SPAWNER_CONFINEMENT_MATRIX.get()));
            helper.assertTrue(matrixReturned, "the matrix should come back when no player takes it");
            helper.succeed();
        });

        r.add("confined_spawner/sneak_click_releases_with_an_item_in_the_off_hand", 40, helper -> {
            confinedChickens(helper, 4, 20);
            ServerLevel level = helper.getLevel();
            BlockPos pos = helper.absolutePos(SPAWNER);
            ServerPlayer player = TestPlayers.connected(level, "OffHandReleaser");
            player.getAbilities().instabuild = false;
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH));
            player.setShiftKeyDown(true);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(helper.getBlockState(SPAWNER).is(Blocks.SPAWNER), "a sneak-click with an empty main hand releases the spawner");
            helper.assertTrue(player.getInventory().contains(new ItemStack(NTItems.SPAWNER_CONFINEMENT_MATRIX.get())),
                    "the matrix goes back to the player");
            helper.assertTrue(player.getOffhandItem().is(Items.TORCH), "the off hand item is untouched");
            helper.succeed();
        });

        r.add("confined_spawner/breaks_into_itself_and_places_back", 40, helper -> {
            ConfinedSpawnerBlockEntity confined = confinedChickens(helper, 6, 25);
            confined.toggleWhitelist();
            confined.setFilterEntry(3, SpawnerFilterEntry.of(new ItemStack(Items.FEATHER)));
            confined.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.FEATHER, 5));
            ServerLevel level = helper.getLevel();
            List<ItemStack> drops = Block.getDrops(helper.getBlockState(SPAWNER), level, helper.absolutePos(SPAWNER), confined, null,
                    new ItemStack(Items.IRON_PICKAXE));
            helper.assertValueEqual(1, drops.size(), "drop count without silk touch");
            ItemStack dropped = drops.getFirst();
            helper.assertTrue(dropped.is(NTBlocks.CONFINED_SPAWNER.get().asItem()), "The confined spawner should drop itself");
            helper.assertTrue(dropped.has(DataComponents.BLOCK_ENTITY_DATA), "The dropped spawner should carry its data");

            BlockPos target = new BlockPos(2, 1, 2);
            helper.setBlock(target.below(), Blocks.STONE.defaultBlockState());
            BlockPos below = helper.absolutePos(target.below());
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, dropped.copy());
            player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false)));

            ConfinedSpawnerBlockEntity placed = helper.getBlockEntity(target, ConfinedSpawnerBlockEntity.class);
            helper.assertValueEqual(6, placed.getSettings().spawnCount(), "spawn count after placing");
            helper.assertTrue(placed.getFilter().isWhitelist(), "filter mode after placing");
            helper.assertTrue(placed.getFilter().get(3) != null && placed.getFilter().get(3).matches(new ItemStack(Items.FEATHER)), "filter entry after placing");
            helper.assertValueEqual(5, count(placed, Items.FEATHER), "stored items travel with the item");
            helper.assertTrue(!SpawnerConfinementMatrixItem.release(level, helper.absolutePos(target), placed, null), "a spawner holding drops cannot be released");
            helper.assertTrue(helper.getBlockState(target).is(NTBlocks.CONFINED_SPAWNER.get()), "a refused release leaves it confined");
            placed.getItemStackHandler().setStackInSlot(0, ItemStack.EMPTY);
            helper.assertTrue(SpawnerConfinementMatrixItem.release(level, helper.absolutePos(target), placed, null), "the emptied spawner can be released");
            SpawnerBlockEntity restored = helper.getBlockEntity(target, SpawnerBlockEntity.class);
            helper.assertValueEqual("minecraft:chicken", restored.saveWithoutMetadata(level.registryAccess())
                    .getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getStringOr("id", ""), "mob after release");
            helper.succeed();
        });

        r.add("confined_spawner/stored_experience_blocks_release_and_survives_mining", 40, helper -> {
            ConfinedSpawnerBlockEntity confined = confinedChickens(helper, 4, 20);
            confined.getFluidTank().setFluid(new FluidStack(NTFluids.EXPERIENCE_ALGAE.getStillFluid(), 500));
            helper.assertTrue(!SpawnerConfinementMatrixItem.release(helper.getLevel(), helper.absolutePos(SPAWNER), confined, null),
                    "stored experience blocks the release");
            helper.assertTrue(helper.getBlockState(SPAWNER).is(NTBlocks.CONFINED_SPAWNER.get()), "it stays confined");
            confined.getItemStackHandler().setStackInSlot(1, new ItemStack(Items.FEATHER, 3));
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
            helper.getLevel().destroyBlock(helper.absolutePos(SPAWNER), true, player);
            AABB around = new AABB(helper.absolutePos(SPAWNER)).inflate(2);
            List<ItemEntity> items = helper.getLevel().getEntitiesOfClass(ItemEntity.class, around);
            helper.assertValueEqual(1, items.size(), "mining drops one item, not the stored contents");
            ItemStack dropped = items.getFirst().getItem();
            helper.assertTrue(dropped.is(NTBlocks.CONFINED_SPAWNER.get().asItem()), "the one drop is the confined spawner");
            helper.assertTrue(dropped.has(DataComponents.BLOCK_ENTITY_DATA), "it carries its contents");
            helper.succeed();
        });

        r.add("confined_spawner/empty_whitelist_stops", 60, helper -> {
            ConfinedSpawnerBlockEntity confined = confinedChickens(helper, 4, 20);
            confined.toggleWhitelist();
            power(helper);
            helper.runAfterDelay(40, () -> {
                helper.assertValueEqual(ConfinedSpawnerBlockEntity.Status.FILTERED, confined.getStatus(), "an empty whitelist allows nothing");
                helper.assertValueEqual(0, confined.getProgress(), "a filtered spawner does not spend power");
                helper.succeed();
            });
        });

        r.add("confined_spawner/full_inventory_pauses", 80, helper -> {
            ConfinedSpawnerBlockEntity confined = confinedChickens(helper, 4, 20);
            for (int slot = 0; slot < ConfinedSpawnerBlockEntity.SLOTS; slot++) {
                confined.getItemStackHandler().setStackInSlot(slot, new ItemStack(Items.STONE, 64));
            }
            power(helper);
            helper.runAfterDelay(40, () -> {
                helper.assertValueEqual(ConfinedSpawnerBlockEntity.Status.FULL, confined.getStatus(), "status with no free slot");
                helper.assertValueEqual(NTConfig.confinedSpawnerPowerBuffer, confined.getBufferedPower(), "a full spawner keeps its buffer topped up");
                confined.getItemStackHandler().setStackInSlot(10, ItemStack.EMPTY);
            });
            helper.runAfterDelay(45, () -> {
                helper.assertValueEqual(ConfinedSpawnerBlockEntity.Status.RUNNING, confined.getStatus(), "freeing a slot resumes the spawner");
                helper.succeed();
            });
        });

        r.add("confined_spawner/filter_and_spawner_survive_reload", 40, helper -> {
            ConfinedSpawnerBlockEntity confined = confinedChickens(helper, 6, 25);
            confined.toggleWhitelist();
            confined.setFilterEntry(3, SpawnerFilterEntry.of(new ItemStack(Items.FEATHER)));
            confined.setFilterEntry(17, new SpawnerFilterEntry(Items.CHICKEN.builtInRegistryHolder(), Optional.of(ItemTags.MEAT)));
            confined.setBufferedPower(321);
            CompoundTag saved = confined.saveWithFullMetadata(helper.getLevel().registryAccess());
            BlockEntity loaded = BlockEntity.loadStatic(helper.absolutePos(SPAWNER), confined.getBlockState(), saved, helper.getLevel().registryAccess());
            helper.assertTrue(loaded instanceof ConfinedSpawnerBlockEntity, "reloads as a confined spawner");
            ConfinedSpawnerBlockEntity copy = (ConfinedSpawnerBlockEntity) loaded;
            helper.assertTrue(copy.getFilter().isWhitelist(), "whitelist mode persists");
            helper.assertTrue(copy.getFilter().get(3) != null && copy.getFilter().get(3).matches(new ItemStack(Items.FEATHER)), "item filter persists");
            helper.assertTrue(copy.getFilter().get(17) != null && copy.getFilter().get(17).tag().equals(Optional.of(ItemTags.MEAT)), "tag filter persists");
            helper.assertValueEqual(321, copy.getBufferedPower(), "buffered AP persists");
            helper.assertValueEqual(6, copy.getSettings().spawnCount(), "spawner settings persist");
            helper.assertTrue(copy.getSpawnerTag() != null, "original spawner data persists");
            helper.succeed();
        });

        r.add("confined_spawner/short_or_unreadable_inventory_loads_at_full_size", 200, helper -> {
            ConfinedSpawnerBlockEntity confined = confinedChickens(helper, 4, 20);
            ItemStackHandler handler = confined.getItemStackHandler();
            handler.setStackInSlot(0, new ItemStack(Items.FEATHER, 5));
            handler.setStackInSlot(1, new ItemStack(Items.BONE, 3));
            handler.setStackInSlot(2, new ItemStack(Items.STRING, 7));
            CompoundTag saved = confined.saveWithFullMetadata(helper.getLevel().registryAccess());
            ListTag stacks = saved.getCompoundOrEmpty("itemhandler").getListOrEmpty("stacks");
            helper.assertValueEqual(ConfinedSpawnerBlockEntity.SLOTS, stacks.size(), "every slot is saved");
            CompoundTag unknown = new CompoundTag();
            unknown.putString("id", "nautec_missing:removed_item");
            unknown.putInt("count", 1);
            stacks.set(1, unknown);
            stacks.remove(stacks.size() - 1);
            try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(Nautec.LOGGER)) {
                confined.loadWithComponents(TagValueInput.create(reporter, helper.getLevel().registryAccess(), saved));
            }
            ItemStackHandler reloaded = confined.getItemStackHandler();
            helper.assertValueEqual(ConfinedSpawnerBlockEntity.SLOTS, reloaded.getSlots(), "a short save still loads every slot");
            helper.assertTrue(reloaded.getStackInSlot(0).is(Items.FEATHER) && reloaded.getStackInSlot(0).getCount() == 5, "slot 0 keeps its feathers");
            helper.assertTrue(reloaded.getStackInSlot(1).isEmpty(), "the unreadable item leaves its own slot empty");
            helper.assertTrue(reloaded.getStackInSlot(2).is(Items.STRING) && reloaded.getStackInSlot(2).getCount() == 7, "later stacks keep their slots");
            power(helper);
            helper.succeedWhen(() -> helper.assertValueEqual(ConfinedSpawnerBlockEntity.Status.RUNNING, confined.getStatus(), "the reloaded spawner runs"));
        });
    }
}
