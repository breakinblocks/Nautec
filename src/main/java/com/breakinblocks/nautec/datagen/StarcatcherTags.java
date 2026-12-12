package com.breakinblocks.nautec.datagen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;

public final class StarcatcherTags {
    public static final String MODID = "starcatcher";
    public static final TagKey<Item> COMMON_FISHES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "common_fishes"));
    public static final TagKey<Item> FISHABLE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "fishable"));
    public static final TagKey<Biome> IS_WARM_OCEAN = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MODID, "is_warm_ocean"));

    private StarcatcherTags() {
    }
}
