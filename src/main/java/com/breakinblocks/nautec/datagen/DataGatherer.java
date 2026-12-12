package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.datagen.loot.ExtraBlockLootTableProvider;
import com.breakinblocks.nautec.datagen.loot.EntityAddonLootTableProvider;
import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.datagen.loot.BlockLootTableProvider;
import com.breakinblocks.nautec.datagen.loot.ChestLootTableProvider;
import com.breakinblocks.nautec.datagen.loot.EntityLootTableProvider;
import com.breakinblocks.nautec.datagen.loot.FishingLootTableProvider;
import com.breakinblocks.nautec.datagen.loot.LootModifierProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Nautec.MODID)
public class DataGatherer {

    @SubscribeEvent
    public static void onGatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        DatapackRegistryProvider.register(event);
        event.lootTable(
                new LootTableProvider.SubProviderEntry(BlockLootTableProvider::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(ChestLootTableProvider::new, LootContextParamSets.CHEST),
                new LootTableProvider.SubProviderEntry(EntityLootTableProvider::new, LootContextParamSets.ENTITY),
                new LootTableProvider.SubProviderEntry(EntityAddonLootTableProvider::new, LootContextParamSets.ENTITY),
                new LootTableProvider.SubProviderEntry(ExtraBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(FishingLootTableProvider::new, LootContextParamSets.FISHING));
        event.advancement(NTAdvancements::new);
        event.recipe(RecipesProvider::new);
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> worldLookup = event.getWorldLookupProvider();
        CompletableFuture<HolderLookup.Provider> reloadableLookup = event.getReloadableLookupProvider();

        generator.addProvider(true, new ItemModelProvider(output));
        generator.addProvider(true, new BlockModelProvider(output));
        generator.addProvider(true, new NTEquipmentAssetProvider(output));
        generator.addProvider(true, new BlockTagProvider(output, worldLookup));
        generator.addProvider(true, new ItemTagProvider(output, worldLookup));
        generator.addProvider(true, new EntityTypeTagProvider(output, worldLookup));
        generator.addProvider(true, new LootModifierProvider(output, reloadableLookup));
        generator.addProvider(true, new BiomeTagProvider(output, worldLookup));
        generator.addProvider(true, new DamageTypeTagProvider(output, worldLookup));
        generator.addProvider(true, new FluidTagProvider(output, worldLookup));
        generator.addProvider(true, new EnchantmentTagProvider(output, worldLookup));
        generator.addProvider(true, new StructureTagProvider(output, worldLookup));
        generator.addProvider(true, new NTCuriosProvider(output, worldLookup));
        generator.addProvider(true, new StarcatcherDataProvider(output));
        generator.addProvider(true, new NTDataMapProvider(output, worldLookup));
        generator.addProvider(true, new BacteriaMaterialProvider(output, worldLookup));
        generator.addProvider(true, new LaserEnchantingProvider(output));
        generator.addProvider(true, new LithostitchedInjectorProvider(output));
        generator.addProvider(true, new EnUsProvider(output));
        generator.addProvider(true, new NTSoundDefinitionsProvider(output));
        generator.addProvider(true, new NTParticleDescriptionProvider(output));
        generator.addProvider(true, new NTSpriteSourceProvider(output, worldLookup));
    }
}
