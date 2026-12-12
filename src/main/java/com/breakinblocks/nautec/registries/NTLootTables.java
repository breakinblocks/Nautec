package com.breakinblocks.nautec.registries;

import com.breakinblocks.nautec.Nautec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public final class NTLootTables {

    public static final ResourceKey<LootTable> CRATE = register("chests/crate");
    public static final ResourceKey<LootTable> RESEARCH_OUTPOST = register("chests/research_outpost");
    public static final ResourceKey<LootTable> BURIED_TREASURE = register("chests/buried_treasure");
    public static final ResourceKey<LootTable> OCEAN_RUINS_SMALL = register("chests/ocean_ruins_small");
    public static final ResourceKey<LootTable> OCEAN_RUINS_BIG = register("chests/ocean_ruins_big");
    public static final ResourceKey<LootTable> GEODE_BARREL = register("chests/geode_barrel");
    public static final ResourceKey<LootTable> GEODE_CRATE = register("chests/geode_crate");
    public static final ResourceKey<LootTable> GEODE_RUSTY_CRATE = register("chests/geode_rusty_crate");
    public static final ResourceKey<LootTable> RUINS_RUSTY_CRATE = register("chests/ruins_rusty_crate");
    public static final ResourceKey<LootTable> SUSPICIOUS_GRAVEL = register("blocks/suspicious_gravel");
    public static final ResourceKey<LootTable> GUARDIAN = register("entities/guardian");
    public static final ResourceKey<LootTable> ELDER_GUARDIAN = register("entities/elder_guardian");
    public static final ResourceKey<LootTable> DROWNED = register("entities/drowned");
    public static final ResourceKey<LootTable> DOLPHIN = register("entities/dolphin");

    public static final ResourceKey<LootTable> LUCKY_ZONE = register("gameplay/lucky_fishing_zone");
    public static final ResourceKey<LootTable> LUCKY_ZONE_CATCH = register("gameplay/lucky_fishing_zone/catch");
    public static final ResourceKey<LootTable> LUCKY_ZONE_TREASURE = register("gameplay/lucky_fishing_zone/treasure");

    private static ResourceKey<LootTable> register(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, Nautec.rl(name));
    }

    private NTLootTables() {}
}
