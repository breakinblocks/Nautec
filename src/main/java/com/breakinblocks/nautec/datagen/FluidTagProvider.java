package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.tags.NTTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

import java.util.concurrent.CompletableFuture;

public class FluidTagProvider extends TagsProvider<Fluid> {

    public FluidTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.FLUID, lookupProvider, Nautec.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        fluid(NTTags.Fluids.BIODIESEL, "biodiesel");
        fluid(NTTags.Fluids.EXPERIENCE, "experience_algae");
        fluid(NTTags.Fluids.OIL, "oil");
    }

    private void fluid(TagKey<Fluid> tag, String name) {
        tag(tag).add(key(name), key(name + "_flowing"));
    }

    private static ResourceKey<Fluid> key(String name) {
        return ResourceKey.create(Registries.FLUID, Nautec.rl(name));
    }
}
