package com.breakinblocks.nautec.datagen;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import top.theillusivec4.curios.api.CuriosDataProvider;

import java.util.concurrent.CompletableFuture;

public class NTCuriosProvider extends CuriosDataProvider {

    public NTCuriosProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(Nautec.MODID, output, registries);
    }

    @Override
    public void generate(HolderLookup.Provider registries) {
        createSlot("battery").size(1).icon(Nautec.rl("slot/empty_battery_slot"));
        createSlot("prism_monocle").size(1).icon(Nautec.rl("slot/empty_monocle_slot"));

        createEntities("battery").addPlayer().addSlots("battery");
        createEntities("prism_monocle").addPlayer().addSlots("prism_monocle");
        createEntities("resonance_charm").addPlayer().addSlots("charm");

        tag("battery").add(RegistryKeys.item(NTItems.PRISMATIC_BATTERY.get()));
        tag("charm").add(RegistryKeys.item(NTItems.RESONANCE_CHARM.get()));
        tag("prism_monocle").add(RegistryKeys.item(NTItems.PRISM_MONOCLE.get()));
    }
}
