package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTSounds;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

public class NTSoundDefinitionsProvider extends SoundDefinitionsProvider {

    public NTSoundDefinitionsProvider(PackOutput output) {
        super(output, Nautec.MODID);
    }

    @Override
    public void registerSounds() {
        add(NTSounds.SUBMARINE_ENGINE, subtitled("submarine.engine")
                .with(sound("minecraft:entity.minecart.riding", SoundDefinition.SoundType.EVENT).volume(0.5).pitch(0.65)));
        add(NTSounds.SUBMARINE_AMBIENT, subtitled("submarine.ambient")
                .with(sound("minecraft:block.conduit.ambient", SoundDefinition.SoundType.EVENT).volume(0.6).pitch(0.9)));
        add(NTSounds.SUBMARINE_DEPLOY, subtitled("submarine.deploy")
                .with(sound("minecraft:block.respawn_anchor.charge", SoundDefinition.SoundType.EVENT).volume(0.7).pitch(1.1)));
        add(NTSounds.SUBMARINE_STOW, subtitled("submarine.stow")
                .with(sound("minecraft:block.respawn_anchor.deplete", SoundDefinition.SoundType.EVENT).volume(0.7).pitch(1.1)));
        add(NTSounds.SUBMARINE_SONAR_PING, subtitled("submarine.sonar_ping")
                .with(sound("minecraft:block.conduit.activate", SoundDefinition.SoundType.EVENT).volume(0.8).pitch(1.35))
                .with(sound("minecraft:block.amethyst_block.resonate", SoundDefinition.SoundType.EVENT).volume(0.7).pitch(1.6)));
        add(NTSounds.SUBMARINE_BOOST, subtitled("submarine.boost")
                .with(sound("minecraft:entity.firework_rocket.launch", SoundDefinition.SoundType.EVENT).volume(0.6).pitch(0.8))
                .with(sound("minecraft:entity.wind_charge.wind_burst", SoundDefinition.SoundType.EVENT).volume(0.7).pitch(0.7)));
        add(NTSounds.SUBMARINE_SHIELD_PULSE, subtitled("submarine.shield_pulse")
                .with(sound("minecraft:block.amethyst_block.resonate", SoundDefinition.SoundType.EVENT).volume(0.9).pitch(0.6))
                .with(sound("minecraft:item.trident.return", SoundDefinition.SoundType.EVENT).volume(0.7).pitch(0.7)));
        add(NTSounds.SUBMARINE_STEALTH, subtitled("submarine.stealth")
                .with(sound("minecraft:entity.illusioner.mirror_move", SoundDefinition.SoundType.EVENT).volume(0.8).pitch(0.8)));
        add(NTSounds.SUBMARINE_LASER_LOOP, subtitled("submarine.laser_loop")
                .with(sound("minecraft:entity.guardian.attack", SoundDefinition.SoundType.EVENT).volume(0.9).pitch(1.15)));
        add(NTSounds.SUBMARINE_TELEPORT_CHARGE, subtitled("submarine.teleport_charge")
                .with(sound("minecraft:block.portal.trigger", SoundDefinition.SoundType.EVENT).volume(0.5).pitch(1.3)));
        add(NTSounds.SUBMARINE_TELEPORT_WHOOSH, subtitled("submarine.teleport_whoosh")
                .with(sound("minecraft:entity.enderman.teleport", SoundDefinition.SoundType.EVENT).volume(0.9).pitch(0.7))
                .with(sound("minecraft:block.portal.travel", SoundDefinition.SoundType.EVENT).volume(0.4).pitch(1.2)));
        add(NTSounds.SUBMARINE_MODULE_INSTALL, subtitled("submarine.module_install")
                .with(sound("minecraft:block.smithing_table.use", SoundDefinition.SoundType.EVENT).volume(0.8).pitch(1.2)));
        add(NTSounds.SUBMARINE_HULL_DAMAGE, subtitled("submarine.hull_damage")
                .with(sound("minecraft:entity.zombie.attack_iron_door", SoundDefinition.SoundType.EVENT).volume(0.8).pitch(0.9))
                .with(sound("minecraft:block.anvil.land", SoundDefinition.SoundType.EVENT).volume(0.25).pitch(1.4)));
        add(NTSounds.SUBMARINE_LOW_POWER, subtitled("submarine.low_power")
                .with(sound("minecraft:block.bell.use", SoundDefinition.SoundType.EVENT).volume(0.7).pitch(0.55)));
        add(NTSounds.GATEWAY_AMBIENT, subtitled("gateway.ambient")
                .with(sound("minecraft:block.portal.ambient", SoundDefinition.SoundType.EVENT).volume(0.25).pitch(0.8)));
        add(NTSounds.GATEWAY_TRAVEL, subtitled("gateway.travel")
                .with(sound("minecraft:entity.enderman.teleport", SoundDefinition.SoundType.EVENT).volume(0.9).pitch(0.8))
                .with(sound("minecraft:block.beacon.power_select", SoundDefinition.SoundType.EVENT).volume(0.5).pitch(1.4)));
        add(NTSounds.GATEWAY_RECODE, subtitled("gateway.recode")
                .with(sound("minecraft:block.amethyst_block.chime", SoundDefinition.SoundType.EVENT).volume(0.8).pitch(1.2)));
        add(NTSounds.GATEWAY_UNLINKED, subtitled("gateway.unlinked")
                .with(sound("minecraft:block.note_block.didgeridoo", SoundDefinition.SoundType.EVENT).volume(0.5).pitch(0.6)));
        add(NTSounds.RESONANCE_CHARGE, subtitled("resonance.charge")
                .with(sound("minecraft:block.amethyst_block.resonate", SoundDefinition.SoundType.EVENT).volume(0.4)));
        add(NTSounds.RESONANCE_CRAFT, subtitled("resonance.craft")
                .with(sound("minecraft:block.amethyst_cluster.place", SoundDefinition.SoundType.EVENT).volume(0.9).pitch(1.3))
                .with(sound("minecraft:block.beacon.activate", SoundDefinition.SoundType.EVENT).volume(0.4).pitch(1.5)));
        add(NTSounds.RESONANCE_VENT, subtitled("resonance.vent")
                .with(sound("minecraft:entity.wind_charge.wind_burst", SoundDefinition.SoundType.EVENT).pitch(0.6))
                .with(sound("minecraft:block.conduit.deactivate", SoundDefinition.SoundType.EVENT).volume(0.7).pitch(0.6)));
        add(NTSounds.PRESSURE_FORGE_WORK, subtitled("pressure_forge.work")
                .with(sound("minecraft:block.blastfurnace.fire_crackle", SoundDefinition.SoundType.EVENT).volume(0.45).pitch(0.7)));
        add(NTSounds.PRESSURE_FORGE_COMPLETE, subtitled("pressure_forge.complete")
                .with(sound("minecraft:block.anvil.use", SoundDefinition.SoundType.EVENT).volume(0.7).pitch(0.9))
                .with(sound("minecraft:block.smithing_table.use", SoundDefinition.SoundType.EVENT).volume(0.6).pitch(0.8)));
        add(NTSounds.DOCK_CLAMP, subtitled("dock.clamp")
                .with(sound("minecraft:block.piston.contract", SoundDefinition.SoundType.EVENT).volume(0.8).pitch(0.7))
                .with(sound("minecraft:block.iron_door.close", SoundDefinition.SoundType.EVENT).volume(0.4).pitch(0.8)));
        add(NTSounds.DOCK_RELEASE, subtitled("dock.release")
                .with(sound("minecraft:block.piston.extend", SoundDefinition.SoundType.EVENT).volume(0.8).pitch(0.8)));
        add(NTSounds.OPTICS_HUM, subtitled("optics.hum")
                .with(sound("minecraft:block.beacon.ambient", SoundDefinition.SoundType.EVENT).volume(0.15).pitch(1.5)));
        add(NTSounds.FUEL_CELL_BURN, subtitled("fuel_cell.burn")
                .with(sound("minecraft:block.brewing_stand.brew", SoundDefinition.SoundType.EVENT).volume(0.35).pitch(0.8)));
        add(NTSounds.WAVE_JET_START, subtitled("wave_jet.start")
                .with(sound("minecraft:item.trident.riptide_1", SoundDefinition.SoundType.EVENT).volume(0.6).pitch(1.3)));
        add(NTSounds.WAVE_JET_LOOP, subtitled("wave_jet.loop")
                .with(sound("minecraft:entity.minecart.riding", SoundDefinition.SoundType.EVENT).volume(0.5).pitch(1.5)));
        add(NTSounds.WAVE_JET_STOP, subtitled("wave_jet.stop")
                .with(sound("minecraft:item.trident.return", SoundDefinition.SoundType.EVENT).volume(0.5).pitch(1.4)));
        add(NTSounds.ATLANTEAN_RIFLE_CHARGE, subtitled("atlantean_rifle.charge")
                .with(sound("nautec:atlantean_rifle/charge")));
        add(NTSounds.ATLANTEAN_RIFLE_FIRE, subtitled("atlantean_rifle.fire")
                .with(sound("nautec:atlantean_rifle/fire")));
        add(NTSounds.ATLANTEAN_RIFLE_SPARK, subtitled("atlantean_rifle.spark")
                .with(sound("minecraft:block.redstone_torch.burnout", SoundDefinition.SoundType.EVENT).volume(0.45).pitch(1.5))
                .with(sound("minecraft:block.redstone_torch.burnout", SoundDefinition.SoundType.EVENT).volume(0.45).pitch(1.9))
                .with(sound("minecraft:block.fire.extinguish", SoundDefinition.SoundType.EVENT).volume(0.3).pitch(1.8)));
        add(NTSounds.SILT_SKIPPER_AMBIENT, subtitled("silt_skipper.ambient")
                .with(sound("nautec:entity/silt_skipper/ambient").volume(0.55).attenuationDistance(12)));
        add(NTSounds.SILT_SKIPPER_HURT, subtitled("silt_skipper.hurt")
                .with(sound("nautec:entity/silt_skipper/hurt").volume(0.8).attenuationDistance(16)));
        add(NTSounds.SILT_SKIPPER_DEATH, subtitled("silt_skipper.death")
                .with(sound("nautec:entity/silt_skipper/death").volume(0.8).attenuationDistance(16)));
        add(NTSounds.SILT_SKIPPER_FLOP, subtitled("silt_skipper.flop")
                .with(sound("nautec:entity/silt_skipper/flop").volume(0.45).attenuationDistance(16)));
        add(NTSounds.LANTERN_JELLY_AMBIENT, subtitled("lantern_jelly.ambient")
                .with(sound("nautec:entity/lantern_jelly/ambient").volume(0.55).attenuationDistance(12)));
        add(NTSounds.LANTERN_JELLY_HURT, subtitled("lantern_jelly.hurt")
                .with(sound("nautec:entity/lantern_jelly/hurt").volume(0.75).attenuationDistance(16)));
        add(NTSounds.LANTERN_JELLY_DEATH, subtitled("lantern_jelly.death")
                .with(sound("nautec:entity/lantern_jelly/death").volume(0.8).attenuationDistance(16)));
        add(NTSounds.LANTERN_JELLY_PULSE, subtitled("lantern_jelly.pulse")
                .with(sound("nautec:entity/lantern_jelly/pulse").volume(0.65).attenuationDistance(12)));
        add(NTSounds.VENT_CRAWLER_AMBIENT, subtitled("vent_crawler.ambient")
                .with(sound("nautec:entity/vent_crawler/ambient").volume(0.65).attenuationDistance(12)));
        add(NTSounds.VENT_CRAWLER_HURT, subtitled("vent_crawler.hurt")
                .with(sound("nautec:entity/vent_crawler/hurt").volume(0.9).attenuationDistance(16)));
        add(NTSounds.VENT_CRAWLER_DEATH, subtitled("vent_crawler.death")
                .with(sound("nautec:entity/vent_crawler/death").volume(0.9).attenuationDistance(16)));
        add(NTSounds.VENT_CRAWLER_STEP, subtitled("vent_crawler.step")
                .with(sound("nautec:entity/vent_crawler/step").volume(0.7).attenuationDistance(12)));
        add(NTSounds.ABYSSAL_MAW_AMBIENT, subtitled("abyssal_maw.ambient")
                .with(sound("nautec:entity/abyssal_maw/ambient").volume(0.75).attenuationDistance(12)));
        add(NTSounds.ABYSSAL_MAW_HURT, subtitled("abyssal_maw.hurt")
                .with(sound("nautec:entity/abyssal_maw/hurt").volume(0.9).attenuationDistance(16)));
        add(NTSounds.ABYSSAL_MAW_DEATH, subtitled("abyssal_maw.death")
                .with(sound("nautec:entity/abyssal_maw/death").volume(0.9).attenuationDistance(16)));
        add(NTSounds.ABYSSAL_MAW_ATTACK, subtitled("abyssal_maw.attack")
                .with(sound("nautec:entity/abyssal_maw/attack").volume(0.85).attenuationDistance(16)));
        add(NTSounds.EXTRADIMENSIONAL_STORAGE_HUM, subtitled("extradimensional_storage.hum")
                .with(sound("nautec:extradimensional/energy_core").attenuationDistance(24)));
        add(NTSounds.RESONANT_VAULT_OPEN, subtitled("resonant_vault.open")
                .with(sound("nautec:resonant/vault_open")));
        add(NTSounds.RESONANT_VAULT_CLOSE, subtitled("resonant_vault.close")
                .with(sound("nautec:resonant/vault_close")));
        add(NTSounds.RESONANT_CISTERN_OPEN, subtitled("resonant_cistern.open")
                .with(sound("nautec:resonant/cistern_open")));
        add(NTSounds.RESONANT_STORAGE_RECODE, subtitled("resonant_storage.recode")
                .with(sound("nautec:resonant/recode")));
    }

    private static SoundDefinition subtitled(String name) {
        return definition().subtitle("subtitles." + Nautec.MODID + "." + name);
    }
}
