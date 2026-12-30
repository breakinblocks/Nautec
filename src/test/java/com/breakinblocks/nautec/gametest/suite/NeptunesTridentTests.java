package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.entities.ThrownNeptunesTrident;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class NeptunesTridentTests {

    public static void register(NTTestRegistrar r) {
        r.add("neptunes_trident/returns_without_a_loyalty_enchant", 80, 1, helper -> {
            ServerLevel level = helper.getLevel();
            helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
            Player thrower = thrower(helper, ItemStack.EMPTY);
            ThrownNeptunesTrident trident = new ThrownNeptunesTrident(level, thrower, new ItemStack(NTItems.NEPTUNES_TRIDENT.get()));
            Vec3 start = helper.absoluteVec(new Vec3(4.5D, 5D, 4.5D));
            trident.setPos(start.x, start.y, start.z);
            trident.setDeltaMovement(0.0, -1.0, 0.0);
            level.addFreshEntity(trident);

            helper.onEachTick(() -> {
                if (trident.isNoPhysics() && trident.getWeaponItem().has(NTDataComponents.SHOCKWAVE_COOLDOWN.get())) {
                    trident.discard();
                    helper.succeed();
                }
            });
            helper.runAfterDelay(70, () -> helper.fail("A landed Neptune's Trident with no enchantments never turned back toward its owner"
                    + " or never released its shockwave: noPhysics=" + trident.isNoPhysics() + ", weapon=" + trident.getWeaponItem()));
        });
    }

    private static Holder<Enchantment> enchantment(ServerLevel level, ResourceKey<Enchantment> key) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    private static Player thrower(GameTestHelper helper, ItemStack stack) {
        Player thrower = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 at = helper.absoluteVec(new Vec3(4.5D, 1D, 1.5D));
        thrower.setPos(at.x, at.y, at.z);
        thrower.setYRot(0.0F);
        thrower.setXRot(0.0F);
        thrower.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return thrower;
    }

    private NeptunesTridentTests() {
    }
}
