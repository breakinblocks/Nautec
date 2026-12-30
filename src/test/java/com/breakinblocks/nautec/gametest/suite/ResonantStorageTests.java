package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.api.gateways.GatewayAddress;
import com.breakinblocks.nautec.content.resonantstorage.FaceMode;
import com.breakinblocks.nautec.content.resonantstorage.ResonantChannel;
import com.breakinblocks.nautec.content.resonantstorage.ResonantCisternBlockEntity;
import com.breakinblocks.nautec.content.resonantstorage.ResonantLink;
import com.breakinblocks.nautec.content.resonantstorage.ResonantStorage;
import com.breakinblocks.nautec.content.resonantstorage.ResonantVaultBlockEntity;
import com.breakinblocks.nautec.content.resonantstorage.VaultStore;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public final class ResonantStorageTests {
    private static final int Y = 1;

    private ResonantStorageTests() {
    }

    private static ResonantVaultBlockEntity vault(GameTestHelper helper, int x, int z, ResonantChannel channel) {
        BlockPos pos = helper.absolutePos(new BlockPos(x, Y, z));
        helper.getLevel().setBlock(pos, NTBlocks.RESONANT_VAULT.get().defaultBlockState(), Block.UPDATE_ALL);
        ResonantVaultBlockEntity vault = (ResonantVaultBlockEntity) helper.getLevel().getBlockEntity(pos);
        vault.link(new ResonantLink(channel, "tester"));
        return vault;
    }

    private static ResonantCisternBlockEntity cistern(GameTestHelper helper, int x, int z, ResonantChannel channel) {
        BlockPos pos = helper.absolutePos(new BlockPos(x, Y, z));
        helper.getLevel().setBlock(pos, NTBlocks.RESONANT_CISTERN.get().defaultBlockState(), Block.UPDATE_ALL);
        ResonantCisternBlockEntity cistern = (ResonantCisternBlockEntity) helper.getLevel().getBlockEntity(pos);
        cistern.link(new ResonantLink(channel, "tester"));
        return cistern;
    }

    private static ResonantChannel fresh() {
        return ResonantChannel.privateTo(UUID.randomUUID());
    }

    private static int insert(@Nullable ResourceHandler<ItemResource> handler, ItemStack stack) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler.insert(ItemResource.of(stack), stack.getCount(), transaction);
            transaction.commit();
            return inserted;
        }
    }

    private static int count(ResourceHandler<ItemResource> handler, ItemStack kind) {
        int total = 0;
        for (int i = 0; i < handler.size(); i++) {
            if (handler.getResource(i).is(kind.getItem())) {
                total += handler.getAmountAsInt(i);
            }
        }
        return total;
    }

    public static void register(NTTestRegistrar r) {
        r.add("resonant_storage/pipes_follow_a_rekeyed_vault", 5, helper -> {
            ResonantChannel first = fresh();
            ResonantChannel second = fresh();
            ResonantVaultBlockEntity vault = vault(helper, 4, 4, first);
            insert(vault.itemHandler(null), new ItemStack(Items.IRON_INGOT, 5));
            BlockCapabilityCache<ResourceHandler<ItemResource>, @Nullable Direction> cache = BlockCapabilityCache.create(
                    Capabilities.Item.BLOCK, helper.getLevel(), vault.getBlockPos(), Direction.UP);
            helper.assertValueEqual(5, count(cache.getCapability(), new ItemStack(Items.IRON_INGOT)), "pipe view before the change");
            vault.link(new ResonantLink(second, "tester"));
            helper.assertValueEqual(0, count(cache.getCapability(), new ItemStack(Items.IRON_INGOT)), "a pipe kept the old channel after a rekey");
            helper.succeed();
        });

        r.add("resonant_storage/expansions_grow_a_vault_and_lock_while_used", 5, helper -> {
            ResonantVaultBlockEntity vault = vault(helper, 4, 4, fresh());
            VaultStore store = vault.vault();
            helper.assertValueEqual(VaultStore.PAGE, store.view().size(), "base capacity");
            insert(store.upgradeSlot(), new ItemStack(NTItems.RESONANT_EXPANSION.get(), 2));
            helper.assertValueEqual(VaultStore.PAGE * 3, store.view().size(), "capacity with two expansions");
            store.setStackAt(VaultStore.PAGE * 2 + 3, new ItemStack(Items.GOLD_INGOT, 4));
            helper.assertValueEqual(0, store.upgradeSlot().removable(), "an expansion could come out while its page held items");
            try (Transaction transaction = Transaction.openRoot()) {
                int taken = store.upgradeSlot().extract(0, ItemResource.of(new ItemStack(NTItems.RESONANT_EXPANSION.get())), 2, transaction);
                helper.assertValueEqual(0, taken, "expansions extracted while needed");
            }
            store.setStackAt(VaultStore.PAGE * 2 + 3, ItemStack.EMPTY);
            helper.assertValueEqual(2, store.upgradeSlot().removable(), "expansions free once the page is empty");
            helper.succeed();
        });

        r.add("resonant_storage/push_side_fills_a_neighbour", 40, helper -> {
            ResonantVaultBlockEntity vault = vault(helper, 4, 4, fresh());
            BlockPos chestPos = vault.getBlockPos().east();
            helper.getLevel().setBlock(chestPos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
            insert(vault.itemHandler(null), new ItemStack(Items.COBBLESTONE, 20));
            vault.setFace(Direction.EAST, FaceMode.PUSH);
            helper.succeedWhen(() -> {
                ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(chestPos);
                int moved = 0;
                for (int i = 0; i < chest.getContainerSize(); i++) {
                    moved += chest.getItem(i).is(Items.COBBLESTONE) ? chest.getItem(i).getCount() : 0;
                }
                helper.assertTrue(moved == 20, "pushed " + moved + " of 20 cobblestone");
            });
        });

        r.add("resonant_storage/pull_side_empties_a_neighbour", 40, helper -> {
            ResonantVaultBlockEntity vault = vault(helper, 4, 4, fresh());
            BlockPos chestPos = vault.getBlockPos().west();
            helper.getLevel().setBlock(chestPos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
            ((ChestBlockEntity) helper.getLevel().getBlockEntity(chestPos)).setItem(0, new ItemStack(Items.REDSTONE, 12));
            vault.setFace(Direction.WEST, FaceMode.PULL);
            helper.succeedWhen(() -> helper.assertTrue(count(vault.itemHandler(null), new ItemStack(Items.REDSTONE)) == 12, "redstone not pulled yet"));
        });

        r.add("resonant_storage/storage_saves_and_loads", 5, helper -> {
            ResonantStorage storage = new ResonantStorage();
            ResonantChannel channel = fresh();
            VaultStore vault = storage.vault(channel);
            insert(vault.upgradeSlot(), new ItemStack(NTItems.RESONANT_EXPANSION.get(), 1));
            vault.setStackAt(VaultStore.PAGE + 1, new ItemStack(Items.DIAMOND, 9));
            storage.cistern(channel).setFluid(new FluidStack(Fluids.LAVA, 4321));
            storage.vault(fresh());
            DynamicOps<Tag> ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
            Tag saved = ResonantStorage.CODEC.encodeStart(ops, storage).getOrThrow();
            ResonantStorage loaded = ResonantStorage.CODEC.parse(ops, saved).getOrThrow();
            VaultStore back = loaded.vault(channel);
            helper.assertValueEqual(1, back.upgrades(), "expansions after a reload");
            helper.assertTrue(back.stackAt(VaultStore.PAGE + 1).is(Items.DIAMOND) && back.stackAt(VaultStore.PAGE + 1).getCount() == 9, "items after a reload");
            helper.assertValueEqual(4321, loaded.cistern(channel).fluid().getAmount(), "fluid after a reload");
            helper.succeed();
        });

        r.add("resonant_storage/drops_keep_the_channel", 5, helper -> {
            ResonantChannel channel = fresh().withAddress(GatewayAddress.uniform(DyeColor.MAGENTA));
            ResonantVaultBlockEntity vault = vault(helper, 4, 4, channel);
            List<ItemStack> drops = Block.getDrops(vault.getBlockState(), helper.getLevel(), vault.getBlockPos(), vault);
            ResonantLink link = drops.isEmpty() ? null : drops.getFirst().get(NTDataComponents.RESONANT_LINK.get());
            helper.assertTrue(link != null && link.channel().equals(channel), "the dropped vault lost its channel, got " + link);
            helper.succeed();
        });
    }
}
