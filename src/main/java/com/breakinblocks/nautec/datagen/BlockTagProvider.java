package com.breakinblocks.nautec.datagen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.tags.NTTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.concurrent.CompletableFuture;

import static com.breakinblocks.nautec.registries.NTBlocks.*;

public class BlockTagProvider extends BlockTagsProvider {

    public BlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Nautec.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(NTTags.Blocks.CULTIVATOR_CLUSTERS)
                .add(RegistryKeys.block(Blocks.AMETHYST_CLUSTER), RegistryKeys.block(NTBlocks.PRISMARINE_CLUSTER.get()))
                .addOptionalTag(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "clusters")))
                .addOptional(optionalBlock("ae2:quartz_cluster"))
                .addOptional(optionalBlock("extendedae:entro_cluster"));
        tag(NTTags.Blocks.CULTIVATOR_SOURCES)
                .add(RegistryKeys.block(Blocks.BUDDING_AMETHYST), RegistryKeys.block(NTBlocks.BUDDING_PRISMARINE.get()))
                .addOptionalTag(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "budding_blocks")))
                .addOptional(optionalBlock("ae2:flawless_budding_quartz"))
                .addOptional(optionalBlock("ae2:flawed_budding_quartz"))
                .addOptional(optionalBlock("ae2:chipped_budding_quartz"))
                .addOptional(optionalBlock("ae2:damaged_budding_quartz"));
        tag(BlockTags.MINEABLE_WITH_AXE,
                NTBlocks.CRATE,
                RUSTY_CRATE);
        tag(BlockTags.MINEABLE_WITH_PICKAXE,
                CRATE,
                RUSTY_CRATE,
                DARK_PRISMARINE_PILLAR,
                CHISELED_DARK_PRISMARINE,
                POLISHED_PRISMARINE,
                AQUARINE_STEEL_BLOCK,
                AQUARINE_COPPER_BLOCK,
                CURRENT_CONDUIT,
                CONDUIT_TAP,
                RESONANT_VAULT,
                RESONANT_CISTERN,
                AQUATIC_CATALYST,
                ADVANCED_AQUATIC_CATALYST,
                SUBMARINE_DOCK,
                PRESSURE_FORGE,
                LASER_PURIFICATION_SMELTER,
                GATEWAY,
                GATEWAY_RING,
                CRYSTAL_CULTIVATOR,
                BACTERIAL_ENRICHMENT_CATALYST,
                RESONANCE_CHAMBER,
                FOCUSING_LENS,
                PRISMARINE_RELAY,
                MIXER,
                OSMOSIS_FILTER,
                DEEP_SEA_RESERVOIR,
                DEEP_SEA_RESERVOIR_PART,
                ABYSSAL_ENCHANTER,
                ABYSSAL_ENCHANTER_PART,
                LASER_CRAFTING_MATRIX,
                CHARGER,
                CONFINED_SPAWNER,
                CRYSTAL_CRADLE,
                LASER_JUNCTION,
                DRAIN,
                DRAIN_WALL,
                DRAIN_PART,
                AUGMENTATION_STATION,
                AUGMENTATION_STATION_EXTENSION,
                AUGMENTATION_STATION_PART,
                BACTERIAL_ANALYZER,
                BACTERIAL_ANALYZER_TOP,
                BACTERIAL_CONTAINMENT_SHIELD,
                BACTERIAL_FUEL_CELL,
                BIO_REACTOR,
                BIO_REACTOR_PART,
                INDUSTRIAL_BIO_REACTOR,
                INDUSTRIAL_BIO_REACTOR_PART,
                MUTATOR,
                GRAFTING_STATION,
                DISTRIBUTOR,
                EXPERIENCE_DISTRIBUTOR,
                BUBBLE_ANCHOR,
                COLONY_REPLICATOR,
                HYDROTHERMAL_VENT,
                PRESSURE_HATCH,
                OXYGEN_DIFFUSER,
                ADVANCED_BACTERIAL_ANALYZER,
                INCUBATOR,
                FISHING_STATION,
                BUDDING_PRISMARINE,
                CAST_IRON_BLOCK,
                ANCHOR,
                OIL_BARREL,
                CREATIVE_POWER_SOURCE,
                CREATIVE_ENERGY_SOURCE,
                ENERGY_CONVERTER,
                TIDAL_ROTOR,
                THERMAL_VENT_TAP,
                COMBUSTION_DYNAMO,
                RESONANCE_NODE,
                CONDUIT_BEACON,
                AQUARINE_DISH_STORAGE,
                DEEP_STEEL_DISH_STORAGE,
                ATLANTIC_GOLD_DISH_STORAGE,
                PRISMATIC_EMITTER,
                UPLINK_ARRAY,
                SATELLITE_ARRAY_TOP,
                FUSION_CASING,
                AQUAMARINE_STRUCTURAL_GLASS,
                CONTAINMENT_COIL,
                FUSION_CONTROLLER,
                LASER_INJECTOR,
                FUSION_COLLECTOR,
                FUSION_PORT,
                EXTRADIMENSIONAL_STORAGE,
                RIFT_CONTAINMENT_FRAME,
                VOID_CONTAINMENT_FRAME,
                ABYSSAL_CONTAINMENT_FRAME,
                EVENT_HORIZON_CONTAINMENT_FRAME);
        tag(BlockTags.NEEDS_DIAMOND_TOOL,
                EXTRADIMENSIONAL_STORAGE,
                RIFT_CONTAINMENT_FRAME,
                VOID_CONTAINMENT_FRAME,
                ABYSSAL_CONTAINMENT_FRAME,
                EVENT_HORIZON_CONTAINMENT_FRAME);
        tag(BlockTags.NEEDS_IRON_TOOL,
                THERMAL_VENT_TAP,
                COMBUSTION_DYNAMO,
                RESONANCE_NODE,
                PRISMATIC_EMITTER,
                UPLINK_ARRAY,
                SATELLITE_ARRAY_TOP);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(RegistryKeys.block(NTBlocks.BIOME_TANK.get()));
        tag(NTTags.Blocks.VENT_HEAT_SOURCES).add(RegistryKeys.block(Blocks.MAGMA_BLOCK), RegistryKeys.block(Blocks.LAVA), RegistryKeys.block(HYDROTHERMAL_VENT.get()));
        tag(Tags.BlockItems.GLASS_BLOCKS.block(), AQUAMARINE_STRUCTURAL_GLASS);
        tag(NTTags.Blocks.LASER_PASSABLE).addTag(Tags.BlockItems.GLASS_BLOCKS.block()).addTag(Tags.BlockItems.GLASS_PANES.block());
        tag(BlockTags.PREVENT_MOB_SPAWNING_INSIDE, HELD_WATER);
        tag(BlockTags.DOORS, PRESSURE_HATCH);
        tag(Tags.BlockItems.BUDDING_BLOCKS.block(), BUDDING_PRISMARINE);
        tag(Tags.BlockItems.BUDS.block(), SMALL_PRISMARINE_BUD, MEDIUM_PRISMARINE_BUD, LARGE_PRISMARINE_BUD);
        tag(Tags.BlockItems.CLUSTERS.block(), PRISMARINE_CLUSTER);
        tag(BlockTags.NEEDS_DIAMOND_TOOL,
                FUSION_CASING,
                AQUAMARINE_STRUCTURAL_GLASS,
                CONTAINMENT_COIL,
                FUSION_CONTROLLER,
                LASER_INJECTOR,
                FUSION_COLLECTOR,
                FUSION_PORT);
        tag(NTTags.Blocks.GATEWAY_RING_CLEARABLE)
                .add(RegistryKeys.block(Blocks.KELP), RegistryKeys.block(Blocks.KELP_PLANT), RegistryKeys.block(Blocks.SEAGRASS), RegistryKeys.block(Blocks.TALL_SEAGRASS), RegistryKeys.block(Blocks.SEA_PICKLE))
                .addTag(BlockTags.CORALS)
                .addTag(BlockTags.WALL_CORALS)
                .add(RegistryKeys.block(DEEP_KELP.get()), RegistryKeys.block(DEEP_KELP_PLANT.get()), RegistryKeys.block(LUMINESCENT_ALGAE.get()), RegistryKeys.block(PRISMARINE_FROND.get()), RegistryKeys.block(VENT_TUBEWORM.get()), RegistryKeys.block(ABYSSAL_CORAL.get()), RegistryKeys.block(GLOW_POLYP.get()));
    }

    private void tag(TagKey<Block> blockTagKey, Block... blocks) {
        TagAppender<Block> tag = tag(blockTagKey);
        for (Block block : blocks) {
            tag.add(RegistryKeys.block(block));
        }
    }

    @SafeVarargs
    private void tag(TagKey<Block> blockTagKey, DeferredBlock<? extends Block>... blocks) {
        TagAppender<Block> tag = tag(blockTagKey);
        for (DeferredBlock<? extends Block> block : blocks) {
            tag.add(RegistryKeys.block(block.get()));
        }
    }

    private static ResourceKey<Block> optionalBlock(String id) {
        return ResourceKey.create(Registries.BLOCK, Identifier.parse(id));
    }
}
