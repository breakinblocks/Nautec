package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.Nautec;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;

import java.util.concurrent.CompletableFuture;

public class NTSpriteSourceProvider extends SpriteSourceProvider {

    public NTSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Nautec.MODID);
    }

    @Override
    protected void gather() {
        atlas(AtlasIds.BLOCKS)
                .addSource(new DirectoryLister("fluid", "fluid/"))
                .addSource(new DirectoryLister("augments", "augments/"));
    }
}
