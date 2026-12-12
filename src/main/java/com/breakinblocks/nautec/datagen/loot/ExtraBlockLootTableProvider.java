package com.breakinblocks.nautec.datagen.loot;

import com.breakinblocks.nautec.registries.NTLootTables;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class ExtraBlockLootTableProvider implements LootTableSubProvider {
    private final LootTableSubProvider.Context writer;

    public ExtraBlockLootTableProvider(LootTableSubProvider.Context writer) {
        this.writer = writer;
    }

    @Override
    public void run() {
        writer.accept(NTLootTables.SUSPICIOUS_GRAVEL, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(Items.DIAMOND)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1))))
                        .add(LootItem.lootTableItem(Items.EMERALD)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(2))))));
    }
}
