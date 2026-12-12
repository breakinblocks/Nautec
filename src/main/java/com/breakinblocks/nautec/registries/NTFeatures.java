package com.breakinblocks.nautec.registries;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.worldgen.feature.GlowGrottoFeature;
import com.breakinblocks.nautec.worldgen.feature.VentFieldFeature;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NTFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, Nautec.MODID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<VentFieldFeature>> VENT_FIELD = FEATURES.register("vent_field",
            () -> VentFieldFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GlowGrottoFeature>> GLOW_GROTTO = FEATURES.register("glow_grotto",
            () -> GlowGrottoFeature.CODEC);

    private NTFeatures() {
    }
}
