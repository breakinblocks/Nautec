package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.nbt.Tag;
import com.breakinblocks.nautec.transfer.TransferCapabilities;
import com.breakinblocks.nautec.content.blockentities.multiblock.controller.AbstractBioReactorBlockEntity;
import com.breakinblocks.nautec.content.blockentities.multiblock.controller.BioReactorBlockEntity;
import com.breakinblocks.nautec.content.items.ReactorUpgradeItem;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import com.breakinblocks.nautec.transfer.ResourceHandler;
import com.breakinblocks.nautec.transfer.item.ItemResource;

public final class BioReactorOverhaulTests {

    private BioReactorOverhaulTests() {
    }

    private static int count(AbstractBioReactorBlockEntity reactor, Item item) {
        int total = 0;
        for (int i = 0; i < reactor.getItemStackHandler().getSlots(); i++) {
            ItemStack stack = reactor.getItemStackHandler().getStackInSlot(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static int count(HopperBlockEntity hopper, Item item) {
        int total = 0;
        for (int i = 0; i < hopper.getContainerSize(); i++) {
            ItemStack stack = hopper.getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static ResourceHandler<ItemResource> items(NTGameTestHelper helper, BlockPos pos, Direction side) {
        return helper.getLevel().getCapability(TransferCapabilities.Item.BLOCK, helper.absolutePos(pos), side);
    }

    public static void register(NTTestRegistrar r) {
        r.add("bio_overhaul/legacy_three_slot_inventory_loads", 40, helper -> {
            BlockPos sourcePos = new BlockPos(2, 1, 2);
            BlockPos targetPos = new BlockPos(6, 1, 6);
            helper.setBlock(sourcePos, NTBlocks.BIO_REACTOR.get().defaultBlockState());
            helper.setBlock(targetPos, NTBlocks.BIO_REACTOR.get().defaultBlockState());
            helper.runAfterDelay(1, () -> {
                BioReactorBlockEntity source = helper.getBlockEntity(sourcePos, BioReactorBlockEntity.class);
                BioReactorBlockEntity target = helper.getBlockEntity(targetPos, BioReactorBlockEntity.class);
                source.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 5));

                CompoundTag tag = source.saveWithoutMetadata(helper.getLevel().registryAccess());
                ListTag stacks = tag.getCompound("itemhandler").getList("stacks", Tag.TAG_COMPOUND);
                while (stacks.size() > 3) {
                    stacks.remove(stacks.size() - 1);
                }
                helper.assertValueEqual(3, tag.getCompound("itemhandler").getList("stacks", Tag.TAG_COMPOUND).size(), "trimmed legacy item list");
                tag.remove("vitality0");
                tag.remove("vitalityCapacity0");

                target.loadWithComponents(tag, helper.getLevel().registryAccess());
                helper.assertValueEqual(source.totalItemSlots(), target.getItemStackHandler().getSlots(), "slot count after loading a three slot save");
                helper.assertValueEqual(5, target.getItemStackHandler().getStackInSlot(0).getCount(), "legacy output slot 0");
                helper.assertTrue(target.getItemStackHandler().getStackInSlot(target.nutrientSlot(1)).isEmpty(), "new nutrient slot should start empty");
                target.getItemStackHandler().setStackInSlot(target.upgradeSlot(1), new ItemStack(NTItems.REACTOR_YIELD_UPGRADE.get()));
                helper.assertValueEqual(1, target.getUpgradeCount(ReactorUpgradeItem.Type.YIELD), "upgrade placed in a slot that did not exist in the old save");
                helper.assertValueEqual(0.0f, target.getVitality(0), "vitality of a legacy save");
                helper.succeed();
            });
        });
    }

}
