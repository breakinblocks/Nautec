package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.world.entity.EntityTypes;
import com.breakinblocks.nautec.content.blockentities.CrateBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

public final class CrateAndCapabilityTests {
    private CrateAndCapabilityTests() {
    }

    private static final BlockPos TARGET = new BlockPos(4, 1, 4);

    public static void register(NTTestRegistrar r) {
        r.add("crate/break_keeps_items_in_drop", 60, helper -> {
            helper.setBlock(TARGET, NTBlocks.CRATE.get());
            helper.runAfterDelay(1, () -> {
                CrateBlockEntity crate = helper.getBlockEntity(TARGET, CrateBlockEntity.class);
                helper.assertTrue(crate != null, "Crate BE missing");
                crate.setItem(0, new ItemStack(Items.DIAMOND, 5));
                crate.setItem(13, new ItemStack(Items.EMERALD, 3));
                helper.getLevel().destroyBlock(helper.absolutePos(TARGET), true);
            });
            helper.runAfterDelay(10, () -> {
                List<ItemEntity> drops = helper.getEntities(EntityTypes.ITEM, TARGET, 4.0);
                List<ItemEntity> crateDrops = drops.stream()
                        .filter(entity -> entity.getItem().is(NTBlocks.CRATE.get().asItem()))
                        .toList();
                helper.assertValueEqual(1, crateDrops.size(), "crate item entity count");
                long looseContents = drops.stream()
                        .filter(entity -> entity.getItem().is(Items.DIAMOND) || entity.getItem().is(Items.EMERALD))
                        .count();
                helper.assertValueEqual(0L, looseContents, "loose spilled content item entities");
                ItemStack dropStack = crateDrops.getFirst().getItem();
                ItemContainerContents contents = dropStack.get(DataComponents.CONTAINER);
                helper.assertTrue(contents != null, "Dropped crate should carry a CONTAINER component");
                helper.assertTrue(contents.getTemplateInSlot(0).orElseThrow().is(Items.DIAMOND), "Slot 0 of dropped crate should be diamonds");
                helper.assertValueEqual(5, contents.getTemplateInSlot(0).orElseThrow().count(), "diamond count in dropped crate");
                helper.assertTrue(contents.getTemplateInSlot(13).orElseThrow().is(Items.EMERALD), "Slot 13 of dropped crate should be emeralds");
                helper.assertValueEqual(3, contents.getTemplateInSlot(13).orElseThrow().count(), "emerald count in dropped crate");
                helper.succeed();
            });
        });

        r.add("crate/replaced_crate_restores_contents", 80, helper -> {
            BlockPos second = new BlockPos(2, 1, 2);
            helper.setBlock(TARGET, NTBlocks.CRATE.get());
            helper.runAfterDelay(1, () -> {
                CrateBlockEntity crate = helper.getBlockEntity(TARGET, CrateBlockEntity.class);
                helper.assertTrue(crate != null, "Crate BE missing");
                crate.setItem(0, new ItemStack(Items.DIAMOND, 5));
                helper.getLevel().destroyBlock(helper.absolutePos(TARGET), true);
            });
            helper.runAfterDelay(10, () -> {
                List<ItemEntity> crateDrops = helper.getEntities(EntityTypes.ITEM, TARGET, 4.0).stream()
                        .filter(entity -> entity.getItem().is(NTBlocks.CRATE.get().asItem()))
                        .toList();
                helper.assertValueEqual(1, crateDrops.size(), "crate item entity count");
                ItemStack dropStack = crateDrops.getFirst().getItem();
                helper.setBlock(second, NTBlocks.CRATE.get());
                CrateBlockEntity placed = helper.getBlockEntity(second, CrateBlockEntity.class);
                helper.assertTrue(placed != null, "Replaced crate BE missing");
                placed.applyComponentsFromItemStack(dropStack);
                helper.assertTrue(placed.getItem(0).is(Items.DIAMOND), "Replaced crate slot 0 should be diamonds");
                helper.assertValueEqual(5, placed.getItem(0).getCount(), "diamond count after re-placing crate");
                helper.succeed();
            });
        });
    }

}
