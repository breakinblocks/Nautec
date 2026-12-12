package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.content.items.SeaEyeTarget;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.concurrent.CompletableFuture;

public class StructureTagProvider extends TagsProvider<Structure> {

    public StructureTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.STRUCTURE, lookupProvider, Nautec.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(SeaEyeTarget.CRYSTAL_GEODES.structures()).add(NTStructureData.STONE_CRYSTAL_GEODE, NTStructureData.DEEPSLATE_CRYSTAL_GEODE);
        tag(SeaEyeTarget.GATEWAYS.structures()).add(NTStructureData.UNDERWATER_GATEWAY);
        tag(SeaEyeTarget.NAUTEC_RUINS.structures()).add(NTStructureData.RUINS_1);
        tag(SeaEyeTarget.OCEAN_MONUMENTS.structures()).add(BuiltinStructures.OCEAN_MONUMENT);
        tag(SeaEyeTarget.OCEAN_RUINS.structures()).addTag(StructureTags.OCEAN_RUIN);
        tag(SeaEyeTarget.RESEARCH_OUTPOSTS.structures()).add(NTStructureData.RESEARCH_OUTPOST);
    }
}
