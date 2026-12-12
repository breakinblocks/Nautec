package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTParticles;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.data.ParticleDescriptionProvider;

import java.util.function.Supplier;

public class NTParticleDescriptionProvider extends ParticleDescriptionProvider {

    public NTParticleDescriptionProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void addDescriptions() {
        single(NTParticles.ABYSSAL_MOTE, "abyssal_mote");
        single(NTParticles.BOOST_TRAIL, "boost_trail");
        single(NTParticles.CRYSTAL_MOTE, "crystal_mote");
        single(NTParticles.GLOW_SPORE, "glow_spore");
        single(NTParticles.LASER_SPARK, "laser_spark");
        single(NTParticles.SHIELD_RING, "shield_ring");
        single(NTParticles.SONAR_MOTE, "sonar_mote");
        single(NTParticles.TELEPORT_SWIRL, "teleport_swirl");
        single(NTParticles.THRUSTER_WAKE, "thruster_wake");
        single(NTParticles.VENT_BUBBLE, "vent_bubble");
    }

    private void single(Supplier<? extends ParticleType<?>> type, String texture) {
        spriteSet(type.get(), Nautec.rl(texture));
    }
}
