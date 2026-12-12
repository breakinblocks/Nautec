package com.breakinblocks.nautec.datagen.loot;

import com.breakinblocks.nautec.registries.NTItems;
import com.breakinblocks.nautec.registries.NTLootTables;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class EntityAddonLootTableProvider implements LootTableSubProvider {
    private final LootTableSubProvider.Context writer;

    public EntityAddonLootTableProvider(LootTableSubProvider.Context writer) {
        this.writer = writer;
    }

    @Override
    public void run() {
        writer.accept(NTLootTables.DOLPHIN, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(NTItems.DOLPHIN_FIN.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1))))));
        writer.accept(NTLootTables.DROWNED, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(NTItems.BROKEN_WHISK.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1))))
                        .add(LootItem.lootTableItem(NTItems.DROWNED_LUNGS.get()).setWeight(1)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1))))));
        writer.accept(NTLootTables.ELDER_GUARDIAN, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(3))
                        .add(LootItem.lootTableItem(NTItems.ANCIENT_VALVE.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1))))
                        .add(LootItem.lootTableItem(NTItems.RUSTY_GEAR.get()).setWeight(5)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))
                        .add(LootItem.lootTableItem(NTItems.BURNT_COIL.get()).setWeight(5)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3))))
                        .add(LootItem.lootTableItem(NTItems.ELDRITCH_HEART.get()).setWeight(5)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1))))));
        writer.accept(NTLootTables.GUARDIAN, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(NTItems.ANCIENT_VALVE.get()).setWeight(3)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3))))
                        .add(LootItem.lootTableItem(NTItems.BURNT_COIL.get()).setWeight(4)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))
                        .add(LootItem.lootTableItem(NTItems.GUARDIAN_EYE.get()).setWeight(1)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1))))));
    }
}
