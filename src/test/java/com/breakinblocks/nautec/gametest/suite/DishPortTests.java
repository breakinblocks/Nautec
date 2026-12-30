package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.api.bacteria.Bacteria;
import com.breakinblocks.nautec.api.bacteria.BacteriaInstance;
import com.breakinblocks.nautec.capabilities.NTCapabilities;
import com.breakinblocks.nautec.capabilities.bacteria.IBacteriaStorage;
import com.breakinblocks.nautec.content.blockentities.MutatorBlockEntity;
import com.breakinblocks.nautec.content.blockentities.multiblock.controller.BioReactorBlockEntity;
import com.breakinblocks.nautec.registries.NTBacterias;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class DishPortTests {
    private static final BlockPos MACHINE = new BlockPos(4, 1, 4);

    private DishPortTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("dish_port/mutator_reuses_the_emptied_dish", 40, helper -> {
            helper.setBlock(MACHINE, NTBlocks.MUTATOR.get());
            MutatorBlockEntity mutator = helper.getBlockEntity(MACHINE, MutatorBlockEntity.class);
            mutator.getItemStackHandler().setStackInSlot(MutatorBlockEntity.DISH_IN, dish(colony(helper, NTBacterias.LITHOPHILES, 50)));

            helper.runAfterDelay(12, () -> {
                helper.assertValueEqual(NTBacterias.LITHOPHILES, mutator.getBacteriaStorage().getBacteria(0).getBacteria(), "colony loaded");
                ItemStack held = mutator.getItemStackHandler().getStackInSlot(MutatorBlockEntity.DISH_IN);
                helper.assertTrue(held.is(NTItems.PETRI_DISH.get()) && contents(held).isEmpty(), "The emptied dish should wait in the port");
                helper.assertTrue(mutator.getItemStackHandler().getStackInSlot(MutatorBlockEntity.DISH_EMPTY_OUT).isEmpty(),
                        "Nothing should go to the old empty dish slot");
                mutator.getBacteriaStorage().setBacteria(0, BacteriaInstance.EMPTY);
                mutator.getBacteriaStorage().setBacteria(1, colony(helper, NTBacterias.CALCIOPHILES, 30));
            });
            helper.runAfterDelay(24, () -> {
                BacteriaInstance out = contents(mutator.getItemStackHandler().getStackInSlot(MutatorBlockEntity.DISH_OUT));
                helper.assertValueEqual(NTBacterias.CALCIOPHILES, out.getBacteria(), "the held dish carried the mutation out");
                helper.assertTrue(mutator.getItemStackHandler().getStackInSlot(MutatorBlockEntity.DISH_IN).isEmpty(),
                        "The port should be free for the next colony");
                helper.succeed();
            });
        });

        r.add("dish_port/mutator_reclaims_a_dish_from_the_old_slot", 30, helper -> {
            helper.setBlock(MACHINE, NTBlocks.MUTATOR.get());
            MutatorBlockEntity mutator = helper.getBlockEntity(MACHINE, MutatorBlockEntity.class);
            mutator.getItemStackHandler().setStackInSlot(MutatorBlockEntity.DISH_EMPTY_OUT, new ItemStack(NTItems.PETRI_DISH.get()));
            mutator.getBacteriaStorage().setBacteria(1, colony(helper, NTBacterias.CALCIOPHILES, 30));

            helper.runAfterDelay(12, () -> {
                helper.assertTrue(mutator.getItemStackHandler().getStackInSlot(MutatorBlockEntity.DISH_EMPTY_OUT).isEmpty(), "old slot emptied");
                BacteriaInstance out = contents(mutator.getItemStackHandler().getStackInSlot(MutatorBlockEntity.DISH_OUT));
                helper.assertValueEqual(NTBacterias.CALCIOPHILES, out.getBacteria(), "the reclaimed dish took the result out");
                helper.succeed();
            });
        });

        r.add("dish_port/mutator_waits_when_input_is_taken", 30, helper -> {
            helper.setBlock(MACHINE, NTBlocks.MUTATOR.get());
            MutatorBlockEntity mutator = helper.getBlockEntity(MACHINE, MutatorBlockEntity.class);
            mutator.getBacteriaStorage().setBacteria(0, colony(helper, NTBacterias.LITHOPHILES, 50));
            mutator.getItemStackHandler().setStackInSlot(MutatorBlockEntity.DISH_IN, dish(colony(helper, NTBacterias.HALOTROPHS, 40)));

            helper.runAfterDelay(12, () -> {
                helper.assertValueEqual(NTBacterias.LITHOPHILES, mutator.getBacteriaStorage().getBacteria(0).getBacteria(), "input strain untouched");
                helper.assertFalse(contents(mutator.getItemStackHandler().getStackInSlot(MutatorBlockEntity.DISH_IN)).isEmpty(),
                        "A dish that cannot load should wait in the port");
                helper.succeed();
            });
        });

        r.add("dish_port/reactor_automation_round_trip", 60, helper -> {
            helper.setBlock(MACHINE, NTBlocks.BIO_REACTOR.get());
            BioReactorBlockEntity reactor = helper.getBlockEntity(MACHINE, BioReactorBlockEntity.class);
            reactor.getBacteriaStorage().setBacteria(0, colony(helper, NTBacterias.LITHOPHILES, 80));
            reactor.setVitality(0, 500);
            ResourceHandler<ItemResource> side = helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(MACHINE), Direction.NORTH);
            helper.assertTrue(side != null, "The reactor should expose items to automation");

            ItemStack loaded = dish(colony(helper, NTBacterias.CALCIOPHILES, 60));
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertValueEqual(1, side.insert(reactor.dishInSlot(), ItemResource.of(loaded), 1, tx), "dish pushed into the port");
                tx.commit();
            }

            helper.runAfterDelay(12, () -> {
                helper.assertValueEqual(NTBacterias.CALCIOPHILES, reactor.getBacteriaStorage().getBacteria(1).getBacteria(),
                        "The colony should load into the first empty slot");
                ItemStack empty = reactor.getItemStackHandler().getStackInSlot(reactor.dishEmptyOutSlot());
                helper.assertTrue(empty.is(NTItems.PETRI_DISH.get()) && contents(empty).isEmpty(), "The emptied dish should be in the empty dish output");
                helper.assertTrue(reactor.getItemStackHandler().getStackInSlot(reactor.dishOutSlot()).isEmpty(), "Nothing in the colony output yet");
                try (Transaction tx = Transaction.openRoot()) {
                    helper.assertValueEqual(1, side.extract(reactor.dishEmptyOutSlot(), ItemResource.of(empty), 1, tx), "empty dish pulled out");
                    tx.commit();
                }
                helper.assertValueEqual(0, insert(side, reactor.dishInSlot(), new ItemStack(NTItems.PETRI_DISH.get())),
                        "an empty dish waits outside while no colony is Senescent");
                BacteriaInstance aged = reactor.getBacteriaStorage().getBacteria(0).copy();
                aged.setAge(aged.getStats().lifespan() + 100L);
                reactor.getBacteriaStorage().setBacteria(0, aged);
                helper.assertValueEqual(1, insert(side, reactor.dishInSlot(), new ItemStack(NTItems.PETRI_DISH.get())),
                        "an empty dish goes in once a colony is Senescent");
            });
            helper.runAfterDelay(24, () -> {
                helper.assertTrue(reactor.getBacteriaStorage().getBacteria(0).isEmpty(), "The Senescent colony is taken out even though it is fed");
                helper.assertValueEqual(NTBacterias.CALCIOPHILES, reactor.getBacteriaStorage().getBacteria(1).getBacteria(),
                        "The freshly loaded colony stays");
                BacteriaInstance out = contents(reactor.getItemStackHandler().getStackInSlot(reactor.dishOutSlot()));
                helper.assertValueEqual(NTBacterias.LITHOPHILES, out.getBacteria(), "unloaded strain");
                helper.succeed();
            });
        });

        r.add("dish_port/full_reactor_swaps_out_the_oldest_senescent", 40, helper -> {
            helper.setBlock(MACHINE, NTBlocks.BIO_REACTOR.get());
            BioReactorBlockEntity reactor = helper.getBlockEntity(MACHINE, BioReactorBlockEntity.class);
            int hungry = reactor.getColonySlots() - 1;
            int oldest = 1;
            for (int slot = 0; slot < reactor.getColonySlots(); slot++) {
                reactor.getBacteriaStorage().setBacteria(slot, colony(helper, NTBacterias.LITHOPHILES, 80 + slot));
                reactor.setVitality(slot, slot == hungry ? 10 : 500);
            }
            ResourceHandler<ItemResource> side = items(helper);
            helper.assertValueEqual(0, insert(side, reactor.dishInSlot(), dish(colony(helper, NTBacterias.CALCIOPHILES, 60))),
                    "a full reactor with no senescent colony keeps the dish out");

            for (int slot = 0; slot <= oldest; slot++) {
                BacteriaInstance aged = colony(helper, NTBacterias.LITHOPHILES, 80 + slot);
                aged.setAge(aged.getStats().lifespan() + 100L * (slot + 1));
                reactor.getBacteriaStorage().setBacteria(slot, aged);
            }
            helper.assertValueEqual(1, insert(side, reactor.dishInSlot(), dish(colony(helper, NTBacterias.CALCIOPHILES, 60))),
                    "a full reactor takes a colony dish to swap for a senescent colony");

            helper.runAfterDelay(12, () -> {
                helper.assertValueEqual(NTBacterias.CALCIOPHILES, reactor.getBacteriaStorage().getBacteria(oldest).getBacteria(),
                        "The new colony should take the oldest senescent colony's slot");
                helper.assertValueEqual(NTBacterias.LITHOPHILES, reactor.getBacteriaStorage().getBacteria(hungry).getBacteria(),
                        "The colony with the least nutrient buffer stays when it is not senescent");
                BacteriaInstance out = contents(reactor.getItemStackHandler().getStackInSlot(reactor.dishOutSlot()));
                helper.assertValueEqual(NTBacterias.LITHOPHILES, out.getBacteria(), "the old colony leaves in the same dish");
                helper.assertValueEqual(80L + oldest, out.getSize(), "size of the swapped out colony");
                helper.assertTrue(reactor.getItemStackHandler().getStackInSlot(reactor.dishEmptyOutSlot()).isEmpty(), "no empty dish comes out");
                helper.assertValueEqual(0, insert(side, reactor.dishInSlot(), dish(colony(helper, NTBacterias.HALOTROPHS, 60))),
                        "no second swap while the colony output is full");
                helper.succeed();
            });
        });
    }

    static BacteriaInstance colony(GameTestHelper helper, ResourceKey<Bacteria> key, long size) {
        return BacteriaInstance.roll(key, helper.getLevel().registryAccess()).copyWithSize(size);
    }

    static ItemStack dish(BacteriaInstance colony) {
        ItemStack stack = new ItemStack(NTItems.PETRI_DISH.get());
        IBacteriaStorage storage = stack.getCapability(NTCapabilities.BacteriaStorage.ITEM);
        storage.setBacteria(0, colony);
        return stack;
    }

    private static int insert(ResourceHandler<ItemResource> handler, int slot, ItemStack stack) {
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = handler.insert(slot, ItemResource.of(stack), stack.getCount(), tx);
            tx.commit();
            return inserted;
        }
    }

    private static ResourceHandler<ItemResource> items(GameTestHelper helper) {
        return helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(MACHINE), Direction.NORTH);
    }

    private static BacteriaInstance contents(ItemStack stack) {
        IBacteriaStorage storage = stack.getCapability(NTCapabilities.BacteriaStorage.ITEM);
        return storage == null ? BacteriaInstance.EMPTY : storage.getBacteria(0);
    }
}
