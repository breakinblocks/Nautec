package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.world.entity.EntityTypes;
import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.content.entities.SubmarineEntity;
import com.breakinblocks.nautec.content.items.SubmarineAnvilRepair;
import com.breakinblocks.nautec.content.items.submarine.SubmarineModuleType;
import com.breakinblocks.nautec.content.items.submarine.TeleportModuleItem;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.components.ComponentPowerStorage;
import com.breakinblocks.nautec.data.components.TeleportAnchor;
import com.breakinblocks.nautec.registries.NTEntities;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;

public final class SubmarineTests {
    private static final BlockPos SUB_POS = new BlockPos(4, 2, 4);

    private SubmarineTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("submarine/refuses_to_launch_on_land", 40, helper -> helper.runAfterDelay(1, () -> {
            Player lubber = helper.makeMockPlayer(GameType.SURVIVAL);
            BlockPos stand = helper.absolutePos(new BlockPos(4, 2, 4));
            lubber.snapTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, 0F, 0F);
            lubber.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NTItems.SUBMARINE.get()));

            InteractionResult result = NTItems.SUBMARINE.get().use(helper.getLevel(), lubber, InteractionHand.MAIN_HAND);
            helper.assertFalse(result.consumesAction(), "a submersible should not launch on dry land");

            List<SubmarineEntity> launched = helper.getLevel().getEntitiesOfClass(SubmarineEntity.class,
                    new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(12D));
            helper.assertTrue(launched.isEmpty(), "a submersible was launched onto dry land");
            helper.succeed();
        }));

        r.add("submarine/item_power_roundtrip", 40, helper -> helper.runAfterDelay(1, () -> {
            ItemStack stack = new ItemStack(NTItems.SUBMARINE.get());
            stack.set(NTDataComponents.POWER, new ComponentPowerStorage(9_000, NTConfig.submarinePowerCapacity, 1F));

            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.applyStack(stack);
            helper.assertValueEqual(9_000, submarine.getPowerStored(), "power carried from the item into the submarine");

            ItemStack dropped = submarine.toStack();
            ComponentPowerStorage power = dropped.get(NTDataComponents.POWER);
            helper.assertTrue(power != null, "the dropped submarine lost its power component");
            helper.assertValueEqual(9_000, power.powerStored(), "power carried back out into the item");
            helper.succeed();
        }));

        r.add("submarine/death_drops_damaged_item", 60, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(7_000);
            LivingEntity rider = helper.spawn(EntityTypes.PIG, SUB_POS);
            rider.startRiding(submarine);

            submarine.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1000F);

            helper.assertTrue(submarine.isRemoved(), "a destroyed submarine should be gone");
            helper.assertTrue(rider.isAlive(), "the rider should have been ejected alive");
            helper.assertFalse(rider.isPassenger(), "the rider should no longer be seated");

            List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, submarine.getBoundingBox().inflate(8D),
                    item -> item.getItem().is(NTItems.SUBMARINE.get()));
            helper.assertValueEqual(1, drops.size(), "submarine items dropped on death");

            ItemStack dropped = drops.getFirst().getItem();
            helper.assertTrue(SubmarineAnvilRepair.isBreached(dropped), "the dropped submarine should be marked as breached");
            ComponentPowerStorage power = dropped.get(NTDataComponents.POWER);
            helper.assertTrue(power != null && power.powerStored() == 7_000, "the wreck should keep its stored power");
            helper.succeed();
        }));

        r.add("submarine/module_roundtrip", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            helper.assertFalse(submarine.hasModule(SubmarineModuleType.SONAR), "a fresh submarine should have no modules");

            submarine.setModule(0, new ItemStack(NTItems.SONAR_MODULE.get()));
            ItemStack teleport = new ItemStack(NTItems.TELEPORT_MODULE.get());
            teleport.set(NTDataComponents.TELEPORT_ANCHOR,
                    new TeleportAnchor(GlobalPos.of(Level.OVERWORLD, new BlockPos(10, 20, 30)), 90F));
            submarine.setModule(4, teleport);

            helper.assertTrue(submarine.hasModule(SubmarineModuleType.SONAR), "the sonar module should be installed");
            helper.assertTrue(submarine.hasModule(SubmarineModuleType.TELEPORT), "the teleport module should be installed");
            helper.assertFalse(submarine.hasModule(SubmarineModuleType.SHIELD), "no shield module was installed");
            helper.assertValueEqual(SubmarineEntity.MODULE_SLOTS, submarine.getModuleStacks().size(), "module slots");

            SubmarineEntity rebuilt = spawnSubmarine(helper);
            rebuilt.applyStack(submarine.toStack());

            helper.assertTrue(rebuilt.hasModule(SubmarineModuleType.SONAR), "modules were lost on the way through the item");
            helper.assertTrue(rebuilt.getModule(4).is(NTItems.TELEPORT_MODULE.get()), "the teleport module changed slots");
            TeleportAnchor anchor = TeleportModuleItem.anchorOf(rebuilt.getModule(4));
            helper.assertTrue(anchor != null, "the bound anchor was lost");
            helper.assertValueEqual(new BlockPos(10, 20, 30), anchor.pos().pos(), "bound anchor position");
            helper.assertValueEqual(90F, anchor.yaw(), "bound anchor yaw");
            helper.succeed();
        }));

        r.add("submarine/creative_pilot_no_upkeep", 60, helper -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(5_000);
            Player pilot = helper.makeMockPlayer(GameType.CREATIVE);
            pilot.startRiding(submarine);

            helper.runAfterDelay(10, () -> {
                helper.assertValueEqual(5_000, submarine.getPowerStored(), "power drained despite a creative pilot");
                helper.succeed();
            });
        });
    }

    private static SubmarineEntity spawnSubmarine(GameTestHelper helper) {
        SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), SUB_POS);
        helper.assertTrue(submarine != null, "the submarine failed to spawn");
        return submarine;
    }
}
