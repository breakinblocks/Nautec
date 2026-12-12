package com.breakinblocks.nautec.datagen.loot;

import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import com.breakinblocks.nautec.registries.NTEntities;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public class EntityLootTableProvider extends EntityLootSubProvider {
    public EntityLootTableProvider(LootTableSubProvider.Context output) {
        super(FeatureFlags.VANILLA_SET, output);
    }

    @Override
    protected @NotNull Stream<EntityType<?>> getKnownEntityTypes() {
        return Stream.of(
                NTEntities.SILT_SKIPPER.get(),
                NTEntities.LANTERN_JELLY.get(),
                NTEntities.VENT_CRAWLER.get(),
                NTEntities.ABYSSAL_MAW.get()
        );
    }

    @Override
    public void generate() {
        add(NTEntities.SILT_SKIPPER.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(NTItems.SILT_SKIPPER.get()))));

        add(NTEntities.LANTERN_JELLY.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(NTItems.LUMINOUS_MEMBRANE.get())
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2)))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0.0F, 1.0F))))));

        add(NTEntities.VENT_CRAWLER.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(NTItems.CHITIN_PLATE.get())
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3)))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0.0F, 1.0F))))));

        add(NTEntities.ABYSSAL_MAW.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(NTItems.ABYSSAL_ORGAN.get())
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0.0F, 1.0F))))));
    }
}
