package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.resonance.ResonanceNetwork;
import com.breakinblocks.nautec.content.resonance.ResonanceNetworks;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class ResonanceNetworkTests {
    private ResonanceNetworkTests() {
    }

    private static ServerPlayer player(GameTestHelper helper, String name) {
        return new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), name),
                ClientInformation.createDefault());
    }

    public static void register(NTTestRegistrar r) {
        r.add("resonance/networks_are_written_to_disk", 20, helper -> {
            ServerPlayer owner = player(helper, "Saver");
            ResonanceNetworks networks = ResonanceNetworks.get(helper.getLevel().getServer());
            ResonanceNetwork network = networks.create(owner, "Saved grid").network();
            networks.trust(owner, network.id(), UUID.randomUUID(), "Friend");
            helper.assertTrue(networks.isDirty(), "creating a network marks the data for saving");
            helper.getLevel().getServer().overworld().getDataStorage().saveAndJoin();
            helper.assertFalse(networks.isDirty(), "saving writes it out");

            Tag encoded = ResonanceNetworks.CODEC.encodeStart(NbtOps.INSTANCE, networks).getOrThrow();
            ResonanceNetworks decoded = ResonanceNetworks.CODEC.parse(NbtOps.INSTANCE, encoded).getOrThrow();
            ResonanceNetwork loaded = decoded.get(network.id());
            helper.assertTrue(loaded != null, "the network comes back after loading");
            helper.assertValueEqual(loaded.name(), "Saved grid", "name");
            helper.assertValueEqual(loaded.owner(), owner.getUUID(), "owner");
            helper.assertValueEqual(loaded.trusted().size(), 1, "trusted players");
            networks.delete(owner, network.id());
            helper.succeed();
        });
    }
}
