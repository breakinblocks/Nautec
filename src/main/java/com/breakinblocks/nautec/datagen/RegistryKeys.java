package com.breakinblocks.nautec.datagen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public final class RegistryKeys {
    private RegistryKeys() {
    }

    public static ResourceKey<Block> block(Block block) {
        return block.builtInRegistryHolder().key();
    }

    public static ResourceKey<Item> item(ItemLike item) {
        return item.asItem().builtInRegistryHolder().key();
    }

    public static ResourceKey<EntityType<?>> entity(EntityType<?> type) {
        return type.builtInRegistryHolder().key();
    }
}
