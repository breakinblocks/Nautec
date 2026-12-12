package com.breakinblocks.nautec.datagen;

import net.neoforged.neoforge.common.Tags;
import com.breakinblocks.nautec.worldgen.feature.GlowGrottoFeature;
import com.breakinblocks.nautec.worldgen.feature.VentFieldFeature;
import com.breakinblocks.nautec.NTRegistries;
import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTBacterias;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTDamageTypes;
import com.breakinblocks.nautec.worldgen.NTBiomes;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;

public final class DatapackRegistryProvider {

    public static ResourceKey<Feature> registerConfigKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Nautec.rl(name));
    }
    public static ResourceKey<PlacedFeature> registerPlaceKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Nautec.rl(name));
    }

    private DatapackRegistryProvider() {
    }

    public static final ResourceKey<Feature> PRISMARINE_SAND_BEACH_KEY = registerConfigKey("prismarine_sand_beach");
    public static final ResourceKey<PlacedFeature> PRISMARINE_SAND_BEACH_PLACE_KEY = registerPlaceKey("prismarine_sand_beach");

    public static final ResourceKey<Feature> PRISMARINE_SAND_OCEAN_KEY = registerConfigKey("prismarine_sand_ocean");
    public static final ResourceKey<PlacedFeature> PRISMARINE_SAND_OCEAN_PLACE_KEY = registerPlaceKey("prismarine_sand_ocean");

    public static final ResourceKey<Feature> VENT_BASALT_KEY = registerConfigKey("vent_basalt");
    public static final ResourceKey<PlacedFeature> VENT_BASALT_PLACE_KEY = registerPlaceKey("vent_basalt");
    public static final ResourceKey<Feature> VENT_MAGMA_KEY = registerConfigKey("vent_magma");
    public static final ResourceKey<PlacedFeature> VENT_MAGMA_PLACE_KEY = registerPlaceKey("vent_magma");

    public static final ResourceKey<Feature> REEF_PRISMARINE_KEY = registerConfigKey("reef_prismarine");
    public static final ResourceKey<PlacedFeature> REEF_PRISMARINE_PLACE_KEY = registerPlaceKey("reef_prismarine");

    public static final ResourceKey<Feature> DEEP_KELP_KEY = registerConfigKey("deep_kelp");
    public static final ResourceKey<PlacedFeature> DEEP_KELP_PLACE_KEY = registerPlaceKey("deep_kelp");
    public static final ResourceKey<Feature> LUMINESCENT_ALGAE_KEY = registerConfigKey("luminescent_algae");
    public static final ResourceKey<PlacedFeature> LUMINESCENT_ALGAE_PLACE_KEY = registerPlaceKey("luminescent_algae");
    public static final ResourceKey<Feature> PRISMARINE_FROND_KEY = registerConfigKey("prismarine_frond");
    public static final ResourceKey<PlacedFeature> PRISMARINE_FROND_PLACE_KEY = registerPlaceKey("prismarine_frond");
    public static final ResourceKey<Feature> VENT_TUBEWORM_KEY = registerConfigKey("vent_tubeworm");
    public static final ResourceKey<PlacedFeature> VENT_TUBEWORM_PLACE_KEY = registerPlaceKey("vent_tubeworm");
    public static final ResourceKey<Feature> ABYSSAL_CORAL_KEY = registerConfigKey("abyssal_coral");
    public static final ResourceKey<PlacedFeature> ABYSSAL_CORAL_PLACE_KEY = registerPlaceKey("abyssal_coral");
    public static final ResourceKey<Feature> GLOW_POLYP_KEY = registerConfigKey("glow_polyp");
    public static final ResourceKey<PlacedFeature> GLOW_POLYP_PLACE_KEY = registerPlaceKey("glow_polyp");

    public static final ResourceKey<Feature> BUDDING_PRISMARINE_KEY = registerConfigKey("budding_prismarine");
    public static final ResourceKey<Feature> REEF_BUDDING_PRISMARINE_KEY = registerConfigKey("reef_budding_prismarine");
    public static final ResourceKey<PlacedFeature> BUDDING_PRISMARINE_PLACE_KEY = registerPlaceKey("budding_prismarine");
    public static final ResourceKey<PlacedFeature> REEF_BUDDING_PRISMARINE_PLACE_KEY = registerPlaceKey("reef_budding_prismarine");
    public static final ResourceKey<PlacedFeature> WARM_OCEAN_BUDDING_PRISMARINE_PLACE_KEY = registerPlaceKey("warm_ocean_budding_prismarine");
    public static final ResourceKey<BiomeModifier> WARM_OCEAN_BUDDING_PRISMARINE_MODIFIER_KEY =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, Nautec.rl("warm_ocean_budding_prismarine"));

    public static final ResourceKey<BiomeModifier> PRISMARINE_SAND_BEACH_MODIFIER_KEY =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, Nautec.rl("prismarine_sand_beach"));
    public static final ResourceKey<BiomeModifier> PRISMARINE_SAND_OCEAN_MODIFIER_KEY =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, Nautec.rl("prismarine_sand_ocean"));

    public static final ResourceKey<Feature> VENT_FIELD_KEY = registerConfigKey("vent_field");
    public static final ResourceKey<PlacedFeature> VENT_FIELD_PLACE_KEY = registerPlaceKey("vent_field");
    public static final ResourceKey<Feature> GLOW_GROTTO_KEY = registerConfigKey("glow_grotto");
    public static final ResourceKey<PlacedFeature> GLOW_GROTTO_PLACE_KEY = registerPlaceKey("glow_grotto");

    private static final RuleTest SAND_REPLACEABLES = new BlockMatchTest(Blocks.SAND);
    private static final RuleTest OCEAN_FLOOR_REPLACEABLES = new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD);
    private static final RuleTest GRAVEL_REPLACEABLES = new BlockMatchTest(Blocks.GRAVEL);

    public static void register(GatherDataRegistryEntriesEvent event) {
        event.add(NTRegistries.BACTERIA_KEY, NTBacterias::bootstrap);
        event.add(Registries.FEATURE, DatapackRegistryProvider::features);
        event.add(Registries.PLACED_FEATURE, DatapackRegistryProvider::placedFeatures);
        event.add(Registries.BIOME, NTBiomes::bootstrap);
        event.add(Registries.DAMAGE_TYPE, NTDamageTypes::bootstrap);
        event.add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, DatapackRegistryProvider::biomeModifiers);
        event.add(Registries.PROCESSOR_LIST, NTStructureData::processorLists);
        event.add(Registries.TEMPLATE_POOL, NTStructureData::templatePools);
        event.add(Registries.STRUCTURE, NTStructureData::structures);
        event.add(Registries.STRUCTURE_SET, NTStructureData::structureSets);
        event.gatherFor("minecraft", NTDensityFunctions.DEEPER_OCEANS)
                .add(Registries.DENSITY_FUNCTION, NTDensityFunctions::bootstrap);
    }

    private static void features(BootstrapContext<Feature> context) {
        List<BlockReplacement> prismarine_sand_config = List.of(
                BlockReplacement.replace(SAND_REPLACEABLES, NTBlocks.PRISMARINE_SAND.get().defaultBlockState())
        );

        context.register(PRISMARINE_SAND_BEACH_KEY, new OreFeature(prismarine_sand_config, 6));
        context.register(PRISMARINE_SAND_OCEAN_KEY, new OreFeature(prismarine_sand_config, 12));

        List<BlockReplacement> vent_basalt_config = List.of(
                BlockReplacement.replace(OCEAN_FLOOR_REPLACEABLES, Blocks.BASALT.defaultBlockState()),
                BlockReplacement.replace(GRAVEL_REPLACEABLES, Blocks.BASALT.defaultBlockState()),
                BlockReplacement.replace(SAND_REPLACEABLES, Blocks.BASALT.defaultBlockState())
        );
        context.register(VENT_BASALT_KEY, new OreFeature(vent_basalt_config, 33));

        List<BlockReplacement> vent_magma_config = List.of(
                BlockReplacement.replace(OCEAN_FLOOR_REPLACEABLES, Blocks.MAGMA_BLOCK.defaultBlockState()),
                BlockReplacement.replace(GRAVEL_REPLACEABLES, Blocks.MAGMA_BLOCK.defaultBlockState())
        );
        context.register(VENT_MAGMA_KEY, new OreFeature(vent_magma_config, 8));

        List<BlockReplacement> reef_prismarine_config = List.of(
                BlockReplacement.replace(OCEAN_FLOOR_REPLACEABLES, Blocks.PRISMARINE.defaultBlockState()),
                BlockReplacement.replace(SAND_REPLACEABLES, Blocks.PRISMARINE.defaultBlockState()),
                BlockReplacement.replace(GRAVEL_REPLACEABLES, Blocks.PRISMARINE.defaultBlockState())
        );
        context.register(REEF_PRISMARINE_KEY, new OreFeature(reef_prismarine_config, 24));

        context.register(VENT_FIELD_KEY, VentFieldFeature.INSTANCE);
        context.register(GLOW_GROTTO_KEY, GlowGrottoFeature.INSTANCE);
        context.register(DEEP_KELP_KEY, simpleBlockFeature(NTBlocks.DEEP_KELP.get()));
        context.register(LUMINESCENT_ALGAE_KEY, simpleBlockFeature(NTBlocks.LUMINESCENT_ALGAE.get()));
        context.register(PRISMARINE_FROND_KEY, simpleBlockFeature(NTBlocks.PRISMARINE_FROND.get()));
        context.register(VENT_TUBEWORM_KEY, simpleBlockFeature(NTBlocks.VENT_TUBEWORM.get()));
        context.register(ABYSSAL_CORAL_KEY, simpleBlockFeature(NTBlocks.ABYSSAL_CORAL.get()));
        context.register(GLOW_POLYP_KEY, new MultifaceGrowthFeature(NTBlocks.GLOW_POLYP.get(), 12, true, true, true, 0.5f,
                        HolderSet.direct(Blocks.STONE.builtInRegistryHolder(), Blocks.DEEPSLATE.builtInRegistryHolder(),
                                Blocks.ANDESITE.builtInRegistryHolder(), Blocks.DIORITE.builtInRegistryHolder(),
                                Blocks.GRANITE.builtInRegistryHolder(), Blocks.TUFF.builtInRegistryHolder(),
                                Blocks.PRISMARINE.builtInRegistryHolder(), Blocks.GRAVEL.builtInRegistryHolder())));

        List<BlockReplacement> budding_prismarine_config = List.of(
                BlockReplacement.replace(OCEAN_FLOOR_REPLACEABLES, NTBlocks.BUDDING_PRISMARINE.get().defaultBlockState()),
                BlockReplacement.replace(SAND_REPLACEABLES, NTBlocks.BUDDING_PRISMARINE.get().defaultBlockState()),
                BlockReplacement.replace(GRAVEL_REPLACEABLES, NTBlocks.BUDDING_PRISMARINE.get().defaultBlockState())
        );
        context.register(BUDDING_PRISMARINE_KEY, new OreFeature(budding_prismarine_config, 3));

        List<BlockReplacement> reef_budding_prismarine_config = List.of(
                BlockReplacement.replace(new BlockMatchTest(Blocks.PRISMARINE), NTBlocks.BUDDING_PRISMARINE.get().defaultBlockState()),
                BlockReplacement.replace(OCEAN_FLOOR_REPLACEABLES, NTBlocks.BUDDING_PRISMARINE.get().defaultBlockState()),
                BlockReplacement.replace(SAND_REPLACEABLES, NTBlocks.BUDDING_PRISMARINE.get().defaultBlockState()),
                BlockReplacement.replace(GRAVEL_REPLACEABLES, NTBlocks.BUDDING_PRISMARINE.get().defaultBlockState())
        );
        context.register(REEF_BUDDING_PRISMARINE_KEY, new OreFeature(reef_budding_prismarine_config, 3));
    }

    private static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<Feature> configuredFeatures = context.lookup(Registries.FEATURE);

        context.register(PRISMARINE_SAND_BEACH_PLACE_KEY, new PlacedFeature(configuredFeatures.getOrThrow(PRISMARINE_SAND_BEACH_KEY),
                List.of(
                        CountPlacement.of(20),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(
                                VerticalAnchor.absolute(50),
                                VerticalAnchor.absolute(68)
                        ),
                        BiomeFilter.biome()
                )
        ));
        context.register(PRISMARINE_SAND_OCEAN_PLACE_KEY,
                oceanFloorOre(configuredFeatures.getOrThrow(PRISMARINE_SAND_OCEAN_KEY), 10, -4, 0));

        context.register(VENT_BASALT_PLACE_KEY,
                oceanFloorOre(configuredFeatures.getOrThrow(VENT_BASALT_KEY), 24, -12, 0));
        context.register(VENT_MAGMA_PLACE_KEY,
                oceanFloorOre(configuredFeatures.getOrThrow(VENT_MAGMA_KEY), 8, -8, 0));
        context.register(REEF_PRISMARINE_PLACE_KEY,
                oceanFloorOre(configuredFeatures.getOrThrow(REEF_PRISMARINE_KEY), 16, -6, 1));

        context.register(DEEP_KELP_PLACE_KEY, seafloorPlant(configuredFeatures.getOrThrow(DEEP_KELP_KEY), 28));
        context.register(LUMINESCENT_ALGAE_PLACE_KEY, seafloorPlant(configuredFeatures.getOrThrow(LUMINESCENT_ALGAE_KEY), 40));
        context.register(PRISMARINE_FROND_PLACE_KEY, seafloorPlant(configuredFeatures.getOrThrow(PRISMARINE_FROND_KEY), 36));
        context.register(VENT_TUBEWORM_PLACE_KEY, seafloorPlant(configuredFeatures.getOrThrow(VENT_TUBEWORM_KEY), 30));
        context.register(ABYSSAL_CORAL_PLACE_KEY, seafloorPlant(configuredFeatures.getOrThrow(ABYSSAL_CORAL_KEY), 18));
        context.register(GLOW_POLYP_PLACE_KEY, new PlacedFeature(configuredFeatures.getOrThrow(GLOW_POLYP_KEY),
                List.of(
                        CountPlacement.of(64),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(-40), VerticalAnchor.absolute(50)),
                        BiomeFilter.biome()
                )
        ));

        context.register(BUDDING_PRISMARINE_PLACE_KEY, new PlacedFeature(configuredFeatures.getOrThrow(BUDDING_PRISMARINE_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(5),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        OffsetPlacement.vertical(UniformInt.of(-2, -1)),
                        BiomeFilter.biome()
                )
        ));
        context.register(REEF_BUDDING_PRISMARINE_PLACE_KEY, new PlacedFeature(configuredFeatures.getOrThrow(REEF_BUDDING_PRISMARINE_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        OffsetPlacement.vertical(UniformInt.of(-2, -1)),
                        BiomeFilter.biome()
                )
        ));
        context.register(WARM_OCEAN_BUDDING_PRISMARINE_PLACE_KEY, new PlacedFeature(configuredFeatures.getOrThrow(REEF_BUDDING_PRISMARINE_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(12),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        OffsetPlacement.vertical(UniformInt.of(-2, -1)),
                        BiomeFilter.biome()
                )
        ));

        context.register(VENT_FIELD_PLACE_KEY, new PlacedFeature(configuredFeatures.getOrThrow(VENT_FIELD_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(4),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome()
                )
        ));
        context.register(GLOW_GROTTO_PLACE_KEY, new PlacedFeature(configuredFeatures.getOrThrow(GLOW_GROTTO_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(3),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome()
                )
        ));
    }

    private static void biomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        context.register(PRISMARINE_SAND_BEACH_MODIFIER_KEY, new BiomeModifiers.AddFeaturesBiomeModifier(
                context.lookup(Registries.BIOME).getOrThrow(Tags.Biomes.IS_BEACH),
                HolderSet.direct(placed.getOrThrow(PRISMARINE_SAND_BEACH_PLACE_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(PRISMARINE_SAND_OCEAN_MODIFIER_KEY, new BiomeModifiers.AddFeaturesBiomeModifier(
                context.lookup(Registries.BIOME).getOrThrow(Tags.Biomes.IS_OCEAN),
                HolderSet.direct(placed.getOrThrow(PRISMARINE_SAND_OCEAN_PLACE_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(WARM_OCEAN_BUDDING_PRISMARINE_MODIFIER_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        context.lookup(Registries.BIOME).getOrThrow(BiomeTagProvider.HAS_BUDDING_PRISMARINE),
                        HolderSet.direct(context.lookup(Registries.PLACED_FEATURE).getOrThrow(WARM_OCEAN_BUDDING_PRISMARINE_PLACE_KEY)),
                        GenerationStep.Decoration.UNDERGROUND_DECORATION));
    }

    private static Feature simpleBlockFeature(Block block) {
        return new SimpleBlockFeature(BlockStateProvider.of(block));
    }

    private static PlacedFeature oceanFloorOre(Holder<Feature> feature, int count, int minOffset, int maxOffset) {
        return new PlacedFeature(feature, List.of(
                CountPlacement.of(count),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                OffsetPlacement.vertical(UniformInt.of(minOffset, maxOffset)),
                BiomeFilter.biome()
        ));
    }

    private static PlacedFeature seafloorPlant(Holder<Feature> feature, int count) {
        return new PlacedFeature(feature, List.of(
                CountPlacement.of(count),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_TOP_SOLID,
                BiomeFilter.biome()
        ));
    }
}
