package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.content.structures.DeepslateCrystalGeode;
import com.breakinblocks.nautec.content.structures.NTJigsawStructure;
import com.breakinblocks.nautec.content.structures.ResearchOutpost;
import com.breakinblocks.nautec.content.structures.Ruins1;
import com.breakinblocks.nautec.content.structures.StoneCrystalGeode;
import com.breakinblocks.nautec.content.structures.UnderwaterGateway;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTLootTables;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.NopProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosAlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.AppendLoot;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.Passthrough;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.Vec3i;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class NTStructureData {
    public static final ResourceKey<StructureProcessorList> NOP = processorKey("nop");
    public static final ResourceKey<StructureProcessorList> PRISMARINE_SAND_REPLACER = processorKey("prismarine_sand_replacer");
    public static final ResourceKey<StructureProcessorList> REPLACE_WITH_SUSPICIOUS_GRAVEL = processorKey("replace_with_suspicious_gravel");
    public static final ResourceKey<StructureProcessorList> RUSTIFY_CRATES = processorKey("rustify_crates");
    private static final ResourceKey<StructureProcessorList> VANILLA_EMPTY_PROCESSORS =
            ResourceKey.create(Registries.PROCESSOR_LIST, Identifier.withDefaultNamespace("empty"));

    public static final ResourceKey<StructureTemplatePool> DEEPSLATE_CRYSTAL_GEODE_POOL = poolKey("deepslate_crystal_geode");
    public static final ResourceKey<StructureTemplatePool> STONE_CRYSTAL_GEODE_POOL = poolKey("stone_crystal_geode");
    public static final ResourceKey<StructureTemplatePool> RUINS_1_POOL = poolKey("ruins_1");
    public static final ResourceKey<StructureTemplatePool> UNDERWATER_GATEWAY_POOL = poolKey("underwater_gateway");

    public static final ResourceKey<Structure> DEEPSLATE_CRYSTAL_GEODE = structureKey("deepslate_crystal_geode");
    public static final ResourceKey<Structure> STONE_CRYSTAL_GEODE = structureKey("stone_crystal_geode");
    public static final ResourceKey<Structure> RUINS_1 = structureKey("ruins_1");
    public static final ResourceKey<Structure> UNDERWATER_GATEWAY = structureKey("underwater_gateway");
    public static final ResourceKey<Structure> RESEARCH_OUTPOST = structureKey("research_outpost");

    public static final ResourceKey<StructureSet> CRYSTAL_GEODES_SET = setKey("crystal_geodes");
    public static final ResourceKey<StructureSet> RESEARCH_OUTPOSTS_SET = setKey("research_outposts");
    public static final ResourceKey<StructureSet> RUINS_1_SET = setKey("ruins_1");
    public static final ResourceKey<StructureSet> UNDERWATER_GATEWAYS_SET = setKey("underwater_gateways");

    private NTStructureData() {
    }

    public static void processorLists(BootstrapContext<StructureProcessorList> context) {
        context.register(NOP, new StructureProcessorList(List.of(NopProcessor.INSTANCE)));
        context.register(PRISMARINE_SAND_REPLACER, ruleList(Blocks.SAND, 0.2F,
                NTBlocks.PRISMARINE_SAND.get().defaultBlockState(), Passthrough.INSTANCE));
        context.register(REPLACE_WITH_SUSPICIOUS_GRAVEL, ruleList(Blocks.GRAVEL, 0.5F,
                Blocks.SUSPICIOUS_GRAVEL.defaultBlockState().setValue(BlockStateProperties.DUSTED, 0),
                new AppendLoot(NTLootTables.RUINS_RUSTY_CRATE)));
        context.register(RUSTIFY_CRATES, ruleList(NTBlocks.CRATE.get(), 0.5F,
                NTBlocks.RUSTY_CRATE.get().defaultBlockState(), new AppendLoot(NTLootTables.GEODE_RUSTY_CRATE)));
    }

    public static void templatePools(BootstrapContext<StructureTemplatePool> context) {
        HolderGetter<StructureProcessorList> processors = context.lookup(Registries.PROCESSOR_LIST);
        HolderGetter<StructureTemplatePool> pools = context.lookup(Registries.TEMPLATE_POOL);
        Holder<StructureTemplatePool> empty = pools.getOrThrow(Pools.EMPTY);
        context.register(DEEPSLATE_CRYSTAL_GEODE_POOL, singlePool(empty, "deepslate_crystal_geode", processors.getOrThrow(RUSTIFY_CRATES)));
        context.register(STONE_CRYSTAL_GEODE_POOL, singlePool(empty, "stone_crystal_geode", processors.getOrThrow(RUSTIFY_CRATES)));
        context.register(RUINS_1_POOL, singlePool(empty, "ruins_1", processors.getOrThrow(REPLACE_WITH_SUSPICIOUS_GRAVEL)));
        context.register(UNDERWATER_GATEWAY_POOL, singlePool(empty, "underwater_gateway", processors.getOrThrow(VANILLA_EMPTY_PROCESSORS)));
    }

    public static void structures(BootstrapContext<Structure> context) {
        HolderSet<Biome> oceans = context.lookup(Registries.BIOME).getOrThrow(BiomeTags.IS_OCEAN);
        HolderGetter<StructureTemplatePool> pools = context.lookup(Registries.TEMPLATE_POOL);

        context.register(DEEPSLATE_CRYSTAL_GEODE, geode(DeepslateCrystalGeode::new, oceans, pools.getOrThrow(DEEPSLATE_CRYSTAL_GEODE_POOL),
                UniformHeight.of(VerticalAnchor.aboveBottom(5), VerticalAnchor.absolute(-25))));
        context.register(STONE_CRYSTAL_GEODE, geode(StoneCrystalGeode::new, oceans, pools.getOrThrow(STONE_CRYSTAL_GEODE_POOL),
                UniformHeight.of(VerticalAnchor.absolute(-10), VerticalAnchor.absolute(30))));
        context.register(RUINS_1, seafloor(Ruins1::new, oceans, pools.getOrThrow(RUINS_1_POOL)));
        context.register(UNDERWATER_GATEWAY, seafloor(UnderwaterGateway::new, oceans, pools.getOrThrow(UNDERWATER_GATEWAY_POOL)));
        context.register(RESEARCH_OUTPOST, new ResearchOutpost(new Structure.StructureSettings.Builder(oceans)
                .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
                .terrainAdapation(TerrainAdjustment.NONE)
                .spawnOverrides(Map.of(MobCategory.MONSTER, new StructureSpawnOverride(
                        StructureSpawnOverride.BoundingBoxType.PIECE,
                        WeightedList.of(new MobSpawnSettings.SpawnerData(EntityTypes.DROWNED, UniformInt.of(1, 2))))))
                .build()));
    }

    public static void structureSets(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);
        Holder<StructureSet> monuments = context.lookup(Registries.STRUCTURE_SET).getOrThrow(BuiltinStructureSets.OCEAN_MONUMENTS);

        context.register(CRYSTAL_GEODES_SET, new StructureSet(List.of(
                StructureSet.entry(structures.getOrThrow(STONE_CRYSTAL_GEODE), 1),
                StructureSet.entry(structures.getOrThrow(DEEPSLATE_CRYSTAL_GEODE), 1)),
                spread(new Vec3i(8, 0, 8), 918273645, 16, 8, monuments)));
        context.register(RESEARCH_OUTPOSTS_SET, new StructureSet(structures.getOrThrow(RESEARCH_OUTPOST),
                spread(Vec3i.ZERO, 1870451327, 28, 12, monuments)));
        context.register(RUINS_1_SET, new StructureSet(structures.getOrThrow(RUINS_1),
                spread(Vec3i.ZERO, 1224877321, 16, 8, monuments)));
        context.register(UNDERWATER_GATEWAYS_SET, new StructureSet(structures.getOrThrow(UNDERWATER_GATEWAY),
                spread(Vec3i.ZERO, 574839201, 40, 20, monuments)));
    }

    private static StructureProcessorList ruleList(Block input, float probability, BlockState output, RuleBlockEntityModifier modifier) {
        return new StructureProcessorList(List.of(new RuleProcessor(List.of(new ProcessorRule(
                new RandomBlockMatchTest(input, probability), AlwaysTrueTest.INSTANCE, PosAlwaysTrueTest.INSTANCE, output, modifier)))));
    }

    private static StructureTemplatePool singlePool(Holder<StructureTemplatePool> fallback, String template,
                                                   Holder<StructureProcessorList> processors) {
        return new StructureTemplatePool(fallback,
                List.of(Pair.of(StructurePoolElement.single(Nautec.MODID + ":" + template, processors), 1)),
                StructureTemplatePool.Projection.RIGID);
    }

    private static <S extends NTJigsawStructure> S geode(NTJigsawStructure.Factory<S> factory, HolderSet<Biome> biomes,
                                                         Holder<StructureTemplatePool> pool, HeightProvider height) {
        return factory.create(new Structure.StructureSettings.Builder(biomes)
                        .generationStep(GenerationStep.Decoration.VEGETAL_DECORATION)
                        .terrainAdapation(TerrainAdjustment.BURY)
                        .build(),
                pool, Optional.empty(), 1, height, Optional.empty(), 80,
                JigsawStructure.DEFAULT_DIMENSION_PADDING, LiquidSettings.APPLY_WATERLOGGING, true, Optional.of(4));
    }

    private static <S extends NTJigsawStructure> S seafloor(NTJigsawStructure.Factory<S> factory, HolderSet<Biome> biomes,
                                                            Holder<StructureTemplatePool> pool) {
        return factory.create(new Structure.StructureSettings.Builder(biomes)
                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
                        .terrainAdapation(TerrainAdjustment.BEARD_THIN)
                        .build(),
                pool, Optional.empty(), 1, ConstantHeight.of(VerticalAnchor.absolute(1)), Optional.of(Heightmap.Types.OCEAN_FLOOR_WG), 80,
                JigsawStructure.DEFAULT_DIMENSION_PADDING, LiquidSettings.APPLY_WATERLOGGING, false, Optional.empty());
    }

    private static RandomSpreadStructurePlacement spread(Vec3i locateOffset, int salt, int spacing, int separation,
                                                         Holder<StructureSet> exclusion) {
        return new RandomSpreadStructurePlacement(locateOffset,
                AbstractSpreadingStructurePlacement.FrequencyReductionMethod.DEFAULT, 1.0F, salt,
                Optional.of(new AbstractSpreadingStructurePlacement.ExclusionZone(exclusion, 10)),
                spacing, separation, RandomSpreadType.LINEAR);
    }

    private static ResourceKey<StructureProcessorList> processorKey(String name) {
        return ResourceKey.create(Registries.PROCESSOR_LIST, Nautec.rl(name));
    }

    private static ResourceKey<StructureTemplatePool> poolKey(String name) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, Nautec.rl(name));
    }

    private static ResourceKey<Structure> structureKey(String name) {
        return ResourceKey.create(Registries.STRUCTURE, Nautec.rl(name));
    }

    private static ResourceKey<StructureSet> setKey(String name) {
        return ResourceKey.create(Registries.STRUCTURE_SET, Nautec.rl(name));
    }
}
