package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.capabilities.NTCapabilities;
import com.breakinblocks.nautec.capabilities.power.IPowerStorage;
import com.breakinblocks.nautec.content.resonance.ResonanceBinding;
import com.breakinblocks.nautec.content.resonance.ResonanceCharmItem;
import com.breakinblocks.nautec.content.resonance.ResonanceNetwork;
import com.breakinblocks.nautec.content.resonance.ResonanceNetworks;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.registries.NTItems;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public final class ResonanceCharmTests {
    private static final int BUDGET = NTConfig.charmTransferRate * ResonanceCharmItem.INTERVAL;

    private ResonanceCharmTests() {
    }

    private static ServerPlayer player(GameTestHelper helper, String name) {
        return new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), name),
                ClientInformation.createDefault());
    }

    private static ItemStack charm(ResonanceNetwork network) {
        ItemStack charm = new ItemStack(NTItems.RESONANCE_CHARM.get());
        charm.set(NTDataComponents.RESONANCE_BINDING.get(), new ResonanceBinding(network.id(), network.name()));
        return charm;
    }

    public static void register(NTTestRegistrar r) {
        r.add("charm/charges_ap_items_from_the_network", 40, helper -> {
            ServerPlayer owner = player(helper, "CharmOwner");
            ResonanceNetworks networks = ResonanceNetworks.get(helper.getLevel().getServer());
            ResonanceNetwork network = networks.create(owner, "Charm grid").network();
            ItemStack battery = new ItemStack(NTItems.PRISMATIC_BATTERY.get());
            owner.getInventory().setItem(0, battery);
            ResonanceCharmItem.Tuning tuning = ResonanceCharmItem.tuning(charm(network));

            helper.runAfterDelay(2, () -> {
                helper.assertTrue(ResonanceCharmItem.network(owner, tuning) != null, "the owner's charm reaches its network");
                int demand = ResonanceCharmItem.demand(owner, tuning, BUDGET);
                int delivered = ResonanceCharmItem.deliver(owner, tuning, demand);
                IPowerStorage power = owner.getInventory().getItem(0).getCapability(NTCapabilities.PowerStorage.ITEM);
                helper.assertTrue(delivered > 0, "the charm delivered power");
                helper.assertValueEqual(power.getPowerStored(), delivered, "the battery holds what was delivered");
                networks.delete(owner, network.id());
                helper.succeed();
            });
        });
    }
}
