package com.breakinblocks.nautec.datagen.loot;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.loot.AddItemModifier;
import com.breakinblocks.nautec.loot.InLuckyFishingZoneCondition;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTLootTables;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class LootModifierProvider extends GlobalLootModifierProvider {
    public LootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Nautec.MODID);
    }

    private static Optional<Holder<LootItemCondition>> when(LootItemCondition.Builder... conditions) {
        List<Holder<LootItemCondition>> holders = new ArrayList<>(conditions.length);
        for (LootItemCondition.Builder condition : conditions) {
            holders.add(Holder.direct(condition.build()));
        }
        return ConditionUserBuilder.buildCondition(holders);
    }

    @Override
    protected void start() {
        add("lucky_fishing_zone_modifier",
                new AddTableLootModifier(when(LootTableIdCondition.builder(Identifier.parse("gameplay/fishing")),
                        InLuckyFishingZoneCondition.builder()), 0, NTLootTables.LUCKY_ZONE));

        ItemStackTemplate crate = new ItemStackTemplate(NTBlocks.CRATE.asItem(), 1, DataComponentPatch.builder()
                .set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(NTLootTables.CRATE, 0))
                .build());
        add("elder_guardian_modifier",
                new AddTableLootModifier(when(LootTableIdCondition.builder(Identifier.parse("entities/elder_guardian")),
                        LootItemRandomChanceCondition.randomChance(1.0f)), 0, NTLootTables.ELDER_GUARDIAN));
        add("guardian_modifier",
                new AddTableLootModifier(when(LootTableIdCondition.builder(Identifier.parse("entities/guardian")),
                        LootItemRandomChanceCondition.randomChance(0.20f)), 0, NTLootTables.GUARDIAN));
        add("shipwreck_modifier",
                new AddItemModifier(when(LootTableIdCondition.builder(Identifier.parse("chests/shipwreck_treasure")),
                        LootItemRandomChanceCondition.randomChance(0.66f)), 0, crate));
        add("ocean_ruins_modifier",
                new AddItemModifier(when(LootTableIdCondition.builder(Identifier.parse("chests/underwater_ruin_big")).or(LootTableIdCondition.builder(Identifier.parse("chests/underwater_ruin_small"))),
                        LootItemRandomChanceCondition.randomChance(0.66f)), 0, crate));
        add("ocean_ruins_small_loot",
                new AddTableLootModifier(when(LootTableIdCondition.builder(Identifier.parse("chests/underwater_ruin_small")),
                        LootItemRandomChanceCondition.randomChance(0.25f)), 0, NTLootTables.OCEAN_RUINS_SMALL));
        add("ocean_ruins_big_loot",
                new AddTableLootModifier(when(LootTableIdCondition.builder(Identifier.parse("chests/underwater_ruin_big")),
                        LootItemRandomChanceCondition.randomChance(0.25f)), 0, NTLootTables.OCEAN_RUINS_BIG));
        add("suspicious_ruins_sand_modifier",
                new AddItemModifier(when(LootTableIdCondition.builder(Identifier.parse("archaeology/ocean_ruin_warm")),
                        LootItemRandomChanceCondition.randomChance(0.05f)), 0, crate));
        add("drowned_modifier",
                new AddTableLootModifier(when(LootTableIdCondition.builder(Identifier.parse("entities/drowned")),
                        LootItemRandomChanceCondition.randomChance(0.20f)), 0, NTLootTables.DROWNED));
        add("dolphin_modifier",
                new AddTableLootModifier(when(LootTableIdCondition.builder(Identifier.parse("entities/dolphin")),
                        LootItemRandomChanceCondition.randomChance(0.20f)), 0, NTLootTables.DOLPHIN));
        add("buried_treasure",
                new AddTableLootModifier(when(LootTableIdCondition.builder(Identifier.parse("chests/buried_treasure")),
                        LootItemRandomChanceCondition.randomChance(0.45f)), 0, NTLootTables.BURIED_TREASURE));
    }

}
