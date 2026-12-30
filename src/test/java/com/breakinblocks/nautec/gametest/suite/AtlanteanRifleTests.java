package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.world.entity.EntityTypes;
import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.content.items.AtlanteanRifleItem;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.components.ComponentPowerStorage;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

public final class AtlanteanRifleTests {
    private static final BlockPos TARGET = new BlockPos(4, 1, 6);
    private static final Vec3 SHOOTER = new Vec3(4.5D, 1D, 2.5D);

    public static void register(NTTestRegistrar r) {
        r.add("atlantean_rifle/charge_up_neither_fires_nor_draws", 20, 1, helper -> {
            ServerLevel level = helper.getLevel();
            IronGolem target = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, TARGET);
            ItemStack stack = fullRifle();
            Player shooter = shooter(helper, stack);
            int before = stored(stack);
            float health = target.getHealth();

            for (int tick = 0; tick < NTConfig.rifleChargeTicks; tick++) {
                NTItems.ATLANTEAN_RIFLE.get().onUseTick(level, shooter, stack, AtlanteanRifleItem.USE_DURATION - tick);
            }

            if (stored(stack) != before) {
                helper.fail("Charging up drew " + (before - stored(stack)) + " power before the beam existed");
                return;
            }
            if (target.getHealth() != health) {
                helper.fail("Charging up already hurt the golem for " + (health - target.getHealth()));
                return;
            }
            helper.succeed();
        });
    }

    private static ItemStack fullRifle() {
        ItemStack stack = new ItemStack(NTItems.ATLANTEAN_RIFLE.get());
        int capacity = NTConfig.riflePowerCapacity;
        stack.set(NTDataComponents.POWER, new ComponentPowerStorage(capacity, capacity, 0F));
        return stack;
    }

    private static int stored(ItemStack stack) {
        return stack.getOrDefault(NTDataComponents.POWER, ComponentPowerStorage.EMPTY).powerStored();
    }

    private static Player shooter(GameTestHelper helper, ItemStack stack) {
        Player shooter = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 at = helper.absoluteVec(SHOOTER);
        shooter.setPos(at.x, at.y, at.z);
        shooter.setYRot(0.0F);
        shooter.setXRot(0.0F);
        shooter.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return shooter;
    }

    private AtlanteanRifleTests() {
    }
}
