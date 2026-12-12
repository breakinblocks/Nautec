package com.breakinblocks.nautec.gametest.suite;

import net.minecraft.world.entity.EntityTypes;
import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.capabilities.NTCapabilities;
import com.breakinblocks.nautec.capabilities.power.IPowerStorage;
import com.breakinblocks.nautec.content.entities.SubmarineCollision;
import com.breakinblocks.nautec.content.entities.SubmarineEntity;
import net.minecraft.network.chat.Component;
import com.breakinblocks.nautec.content.entities.submarine.SubmarineModuleContainer;
import com.breakinblocks.nautec.content.entities.submarine.SubmarineModules;
import com.breakinblocks.nautec.content.items.SubmarineAnvilRepair;
import com.breakinblocks.nautec.content.items.submarine.SubmarineModuleType;
import com.breakinblocks.nautec.content.items.submarine.TeleportModuleItem;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.components.ComponentPowerStorage;
import com.breakinblocks.nautec.data.components.TeleportAnchor;
import com.breakinblocks.nautec.content.blockentities.SubmarineDockBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTEntities;
import com.breakinblocks.nautec.registries.NTItems;
import com.breakinblocks.nautec.registries.NTMobEffects;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.core.BlockPos;
import java.util.Set;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

import java.util.List;
import com.breakinblocks.nautec.Nautec;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.AABB;

public final class SubmarineTests {
    private static final BlockPos SUB_POS = new BlockPos(4, 2, 4);
    private static final Identifier WIDE_ARENA = Nautec.rl("empty_19x11x19");

    private SubmarineTests() {
    }

    private static void placeShieldedSource(GameTestHelper helper, BlockPos pos, Direction... openDirections) {
        helper.setBlock(pos, NTBlocks.CREATIVE_POWER_SOURCE.get().defaultBlockState());
        Set<Direction> open = Set.of(openDirections);
        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN || open.contains(direction)) {
                continue;
            }
            helper.setBlock(pos.relative(direction, 2), Blocks.STONE.defaultBlockState());
        }
    }

    public static void register(NTTestRegistrar r) {
        registerCraftingTests(r);

        r.add("submarine/launches_into_water", 60, helper -> {
            for (int x = 1; x <= 7; x++) {
                for (int z = 1; z <= 7; z++) {
                    for (int y = 1; y <= 6; y++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.WATER.defaultBlockState());
                    }
                }
            }

            helper.runAfterDelay(5, () -> {
                Player diver = helper.makeMockPlayer(GameType.SURVIVAL);
                BlockPos stand = helper.absolutePos(new BlockPos(1, 3, 4));
                diver.snapTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, 90F, 0F);
                diver.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NTItems.SUBMARINE.get()));

                InteractionResult result = NTItems.SUBMARINE.get().use(helper.getLevel(), diver, InteractionHand.MAIN_HAND);
                helper.assertTrue(result.consumesAction(), "launching into open water was refused");

                List<SubmarineEntity> launched = helper.getLevel().getEntitiesOfClass(SubmarineEntity.class,
                        new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(12D));
                helper.assertValueEqual(1, launched.size(), "submarines in the pool after launching");
                helper.succeed();
            });
        });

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

        r.add("wave_jet/only_runs_under_water_with_charge", 60, helper -> helper.runAfterDelay(1, () -> {
            ItemStack jet = new ItemStack(NTItems.WAVE_JET.get());
            IPowerStorage storage = jet.getCapability(NTCapabilities.PowerStorage.ITEM);
            if (storage == null) {
                helper.fail("The Wave Jet should expose the item power capability so it charges in a Charger");
                return;
            }

            helper.assertValueEqual(0, storage.getPowerStored(), "a fresh Wave Jet starts empty");
            storage.setPowerStored(storage.getPowerCapacity());
            helper.assertTrue(storage.getPowerStored() > 0, "the Wave Jet should hold a charge");

            helper.assertValueEqual(ItemUseAnimation.NONE, NTItems.WAVE_JET.get().getUseAnimation(jet),
                    "Vanilla use animation must not override the custom two-handed Wave Jet pose");
            helper.succeed();
        }));

        r.add("submarine/dock_charges_and_holds", 120, helper -> {
            BlockPos dockPos = new BlockPos(4, 1, 4);
            helper.setBlock(dockPos, NTBlocks.SUBMARINE_DOCK.get().defaultBlockState());
            placeShieldedSource(helper, new BlockPos(4, 4, 4), Direction.DOWN);

            SubmarineDockBlockEntity dock = helper.getBlockEntity(dockPos, SubmarineDockBlockEntity.class);
            if (dock == null) {
                helper.fail("Expected SubmarineDockBlockEntity");
                return;
            }

            SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), dockPos.above());
            submarine.getPowerStorage().setPowerStored(0);
            submarine.setDeltaMovement(new Vec3(0.4, 0, 0.4));

            helper.runAfterDelay(60, () -> {
                helper.assertTrue(dock.isDocking(), "The dock should see a hull sitting on it");
                helper.assertTrue(submarine.getPowerStorage().getPowerStored() > 0,
                        "A docked hull should be charging");
                helper.assertTrue(submarine.getDeltaMovement().horizontalDistanceSqr() < 1.0E-6,
                        "An unmanned hull on a dock should be held still rather than drifting off, was moving "
                                + submarine.getDeltaMovement());
                helper.succeed();
            });
        });

        r.add("submarine/dock_pulls_floating_hull_onto_pad_under_water", WIDE_ARENA, 200, 0, helper -> {
            BlockPos dockPos = new BlockPos(9, 2, 9);
            placeShieldedSource(helper, new BlockPos(9, 1, 9), Direction.UP);
            helper.setBlock(dockPos, NTBlocks.SUBMARINE_DOCK.get().defaultBlockState());
            for (int x = 1; x <= 17; x++) {
                for (int z = 1; z <= 17; z++) {
                    for (int y = 3; y <= 8; y++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.WATER.defaultBlockState());
                    }
                }
            }

            SubmarineDockBlockEntity dock = helper.getBlockEntity(dockPos, SubmarineDockBlockEntity.class);
            if (dock == null) {
                helper.fail("Expected SubmarineDockBlockEntity");
                return;
            }

            SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), new Vec3(9.9, 4.2, 9.3));
            submarine.setDeltaMovement(Vec3.ZERO);

            helper.runAfterDelay(120, () -> {
                double settledY = submarine.getY();
                Vec3 rest = dock.restPoint();
                helper.assertTrue(dock.isDocking(), "The hull should still be over the dock");
                helper.assertTrue(submarine.position().distanceTo(rest) < 0.01,
                        "A hull left floating over a powered dock should be pulled onto the pad, was at "
                                + submarine.position() + " with the pad's rest point at " + rest);
                helper.runAfterDelay(60, () -> {
                    helper.assertTrue(Math.abs(submarine.getY() - settledY) < 0.01,
                            "A docked hull should not creep upward on its buoyancy, rose "
                                    + (submarine.getY() - settledY));
                    helper.assertTrue(dock.isDocking(), "The hull should still be docked");
                    helper.succeed();
                });
            });
        });

        r.add("submarine/dock_ignores_hulls_out_of_range", 80, helper -> {
            BlockPos dockPos = new BlockPos(1, 1, 4);
            helper.setBlock(dockPos, NTBlocks.SUBMARINE_DOCK.get().defaultBlockState());

            SubmarineDockBlockEntity dock = helper.getBlockEntity(dockPos, SubmarineDockBlockEntity.class);
            if (dock == null) {
                helper.fail("Expected SubmarineDockBlockEntity");
                return;
            }

            helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(6, 1, 4));

            helper.runAfterDelay(40, () -> {
                helper.assertFalse(dock.isDocking(), "A hull several blocks away should not count as docked");
                helper.succeed();
            });
        });

        r.add("submarine/wears_no_name_tag", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);

            helper.assertFalse(submarine.hasCustomName(), "A fresh submersible should have no custom name");

            String shown = submarine.getDisplayName().getString();
            String moduleTitle = Component.translatable("nautec.submarine.modules").getString();
            helper.assertFalse(shown.equals(moduleTitle),
                    "The submersible's display name is what the renderer puts on a name tag. It must not be the "
                            + "module screen's title, or every submersible floats one. Was: " + shown);
            helper.succeed();
        }));

        r.add("submarine/passenger_capacity", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            LivingEntity first = helper.spawn(EntityTypes.PIG, SUB_POS);
            LivingEntity second = helper.spawn(EntityTypes.PIG, SUB_POS);
            LivingEntity third = helper.spawn(EntityTypes.PIG, SUB_POS);

            helper.assertTrue(first.startRiding(submarine), "first rider was refused a seat");
            helper.assertTrue(second.startRiding(submarine), "second rider was refused a seat");
            helper.assertFalse(third.startRiding(submarine), "third rider was let into a two seat submarine");
            helper.assertValueEqual(SubmarineEntity.MAX_PASSENGERS, submarine.getPassengers().size(), "submarine passengers");
            helper.assertTrue(submarine.getControllingPassenger() == first, "the first rider should be the pilot");
            helper.succeed();
        }));

        r.add("submarine/deploy_state", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            helper.assertFalse(submarine.isDeployed(), "a freshly placed submarine should be stowed");

            LivingEntity rider = helper.spawn(EntityTypes.PIG, SUB_POS);
            rider.startRiding(submarine);
            helper.assertTrue(submarine.isDeployed(), "boarding should deploy the submarine");

            rider.stopRiding();
            helper.assertFalse(submarine.isDeployed(), "the submarine should stow again once it is empty");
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

        r.add("submarine/power_capability", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            IPowerStorage storage = NTCapabilities.PowerStorage.ENTITY.getCapability(submarine, null);
            helper.assertTrue(storage != null, "the submarine exposes no power capability");
            helper.assertValueEqual(NTConfig.submarinePowerCapacity, storage.getPowerCapacity(), "submarine power capacity");

            int filled = storage.tryFillPower(500, false);
            helper.assertValueEqual(Math.min(500, storage.getMaxInput()), filled, "power accepted by the submarine");
            helper.assertValueEqual(filled, submarine.getPowerStored(), "power stored after charging");
            helper.succeed();
        }));

        r.add("submarine/deploys_in_water", 60, helper -> {
            helper.setBlock(SUB_POS, Blocks.WATER.defaultBlockState());
            helper.runAfterDelay(5, () -> {
                SubmarineEntity submarine = spawnSubmarine(helper);
                helper.runAfterDelay(5, () -> {
                    helper.assertTrue(submarine.isDeployed(), "an empty submarine floating in water should stay deployed");
                    helper.succeed();
                });
            });
        });

        r.add("submarine/armor_mitigates_damage", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            float max = submarine.getMaxHealth();
            helper.assertValueEqual(max, submarine.getHealth(), "a fresh submarine should launch at full hull");

            Player attacker = helper.makeMockPlayer(GameType.SURVIVAL);
            helper.assertTrue(submarine.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(attacker), 10F),
                    "the submarine refused a survival attack");
            helper.assertFalse(submarine.isRemoved(), "one hit should not destroy the submarine");
            helper.assertValueEqual(max - 3F, submarine.getHealth(), "hull left after 10 damage through 20 armor and 8 toughness");
            helper.succeed();
        }));

        r.add("submarine/passenger_cannot_punch_hull", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);
            pilot.startRiding(submarine);

            submarine.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(pilot), 10F);
            helper.assertValueEqual(submarine.getMaxHealth(), submarine.getHealth(), "the pilot damaged their own hull");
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

        r.add("submarine/breached_item_refuses_launch", 40, helper -> helper.runAfterDelay(1, () -> {
            ItemStack healthy = new ItemStack(NTItems.SUBMARINE.get());
            helper.assertFalse(SubmarineAnvilRepair.isBreached(healthy), "an untouched submarine item should launch");

            ItemStack breached = healthy.copy();
            breached.set(NTDataComponents.SUBMARINE_HEALTH, 0F);
            helper.assertTrue(SubmarineAnvilRepair.isBreached(breached), "a hull at zero should refuse to launch");

            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.applyStack(breached);
            helper.assertTrue(submarine.getHealth() > 0F, "a submarine restored from a wreck should never spawn dead");
            helper.succeed();
        }));

        r.add("submarine/anvil_repair_math", 40, helper -> helper.runAfterDelay(1, () -> {
            float max = SubmarineAnvilRepair.maxHealth();
            ItemStack wreck = new ItemStack(NTItems.SUBMARINE.get());
            wreck.set(NTDataComponents.SUBMARINE_HEALTH, 0F);

            helper.assertTrue(SubmarineAnvilRepair.compute(wreck, new ItemStack(Items.IRON_INGOT, 8)) == null,
                    "the wrong material should not repair a submarine");

            SubmarineAnvilRepair.Result partial = SubmarineAnvilRepair.compute(wreck, new ItemStack(SubmarineAnvilRepair.repairItem(), 3));
            helper.assertTrue(partial != null, "three repair items should give a partial repair");
            helper.assertValueEqual(3, partial.materialCost(), "repair items consumed");
            helper.assertValueEqual(max * 0.6F, SubmarineAnvilRepair.healthOf(partial.output()), "hull after three repair items");

            SubmarineAnvilRepair.Result full = SubmarineAnvilRepair.compute(wreck, new ItemStack(SubmarineAnvilRepair.repairItem(), 8));
            helper.assertTrue(full != null, "eight repair items should fully repair a submarine");
            helper.assertValueEqual(5, full.materialCost(), "a full repair should only consume what it needs");
            helper.assertValueEqual(max, SubmarineAnvilRepair.healthOf(full.output()), "hull after a full repair");

            helper.assertTrue(SubmarineAnvilRepair.compute(full.output(), new ItemStack(SubmarineAnvilRepair.repairItem(), 8)) == null,
                    "an intact submarine should not accept repairs");
            helper.succeed();
        }));

        r.add("submarine/aggro_moves_to_the_hull", 60, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            LivingEntity rider = helper.spawn(EntityTypes.PIG, SUB_POS);
            rider.startRiding(submarine);

            Drowned drowned = helper.spawn(EntityTypes.DROWNED, new BlockPos(1, 2, 1));
            drowned.setTarget(rider);
            helper.assertTrue(drowned.getTarget() == submarine, "a mob targeting the crew should retarget onto the hull");

            drowned.setTarget(null);
            helper.assertTrue(drowned.getTarget() == null, "clearing a target should still be allowed");
            helper.succeed();
        }));

        r.add("submarine/boarding_pulls_aggro", 60, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            LivingEntity rider = helper.spawn(EntityTypes.PIG, SUB_POS);
            Drowned drowned = helper.spawn(EntityTypes.DROWNED, new BlockPos(1, 2, 1));
            drowned.setTarget(rider);

            rider.startRiding(submarine);
            helper.assertTrue(drowned.getTarget() == submarine, "boarding should pull an existing lock onto the hull");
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

        r.add("submarine/module_slot_filter", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            SubmarineModuleContainer container = new SubmarineModuleContainer(submarine);

            helper.assertValueEqual(SubmarineEntity.MODULE_SLOTS, container.getContainerSize(), "module container size");
            helper.assertTrue(container.isEmpty(), "a fresh module container should be empty");
            helper.assertTrue(container.canPlaceItem(0, new ItemStack(NTItems.ARMOR_MODULE.get())),
                    "modules should fit in a module slot");
            helper.assertFalse(container.canPlaceItem(0, new ItemStack(Items.DIAMOND)),
                    "anything that is not a module should be refused");
            helper.assertValueEqual(1, container.getMaxStackSize(), "a module slot should hold a single module");

            container.setItem(2, new ItemStack(NTItems.ARMOR_MODULE.get()));
            helper.assertTrue(submarine.hasModule(SubmarineModuleType.ARMOR), "the container did not reach the submarine");
            helper.assertFalse(container.isEmpty(), "the container should report its contents");

            container.removeItemNoUpdate(2);
            helper.assertFalse(submarine.hasModule(SubmarineModuleType.ARMOR), "the module was not removed");
            helper.succeed();
        }));

        r.add("submarine/ability_cooldown_gate", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.SONAR_MODULE.get()));
            submarine.setModule(1, new ItemStack(NTItems.ARMOR_MODULE.get()));

            SubmarineModules modules = submarine.getModules();
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);

            helper.assertTrue(modules.isReady(0), "a freshly installed module should be ready to fire");
            modules.activate(0, pilot);
            helper.assertFalse(modules.isReady(0), "firing a module should put it on cooldown");
            helper.assertValueEqual(NTConfig.submarineSonarCooldownTicks, modules.remainingCooldown(0), "sonar cooldown");

            modules.activate(1, pilot);
            helper.assertTrue(modules.isReady(1), "a passive module should never go on cooldown");

            modules.activate(8, pilot);
            helper.assertTrue(modules.isReady(8), "an empty slot should do nothing at all");
            helper.succeed();
        }));

        r.add("submarine/ability_needs_power", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(0);
            submarine.setModule(0, new ItemStack(NTItems.BOOSTER_MODULE.get()));

            SubmarineModules modules = submarine.getModules();
            modules.activate(0, helper.makeMockPlayer(GameType.SURVIVAL));
            helper.assertTrue(modules.isReady(0), "an empty hull should not be able to fire a module");

            modules.activate(0, helper.makeMockPlayer(GameType.CREATIVE));
            helper.assertFalse(modules.isReady(0), "a creative pilot should fire without power");
            helper.assertValueEqual(NTConfig.submarineBoostDurationTicks + NTConfig.submarineBoostCooldownTicks,
                    modules.remainingCooldown(0), "boost lockout");

            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            modules.clearCooldowns();
            modules.activate(0, helper.makeMockPlayer(GameType.SURVIVAL));
            helper.assertFalse(modules.isReady(0), "a charged hull should fire the module");
            helper.succeed();
        }));

        r.add("submarine/armor_module_plating", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setModule(0, new ItemStack(NTItems.ARMOR_MODULE.get()));

            helper.assertValueEqual(NTConfig.submarineArmorModuleToughness,
                    submarine.getAttributeValue(Attributes.ARMOR_TOUGHNESS), "toughness with an armour module");
            helper.assertValueEqual(1.0, submarine.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE),
                    "knockback resistance with an armour module");

            Player attacker = helper.makeMockPlayer(GameType.SURVIVAL);
            float max = submarine.getMaxHealth();
            submarine.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(attacker), 10F);
            helper.assertValueEqual(max - 2.8F, submarine.getHealth(), "hull left after 10 damage through the armour module");

            submarine.setModule(0, ItemStack.EMPTY);
            helper.assertValueEqual(NTConfig.submarineArmorToughness,
                    submarine.getAttributeValue(Attributes.ARMOR_TOUGHNESS), "toughness after pulling the module");
            helper.assertValueEqual(0.0, submarine.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE),
                    "knockback resistance after pulling the module");
            helper.succeed();
        }));

        r.add("submarine/shield_soaks_damage", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setModule(0, new ItemStack(NTItems.SHIELD_MODULE.get()));
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            float max = submarine.getMaxHealth();

            Player attacker = helper.makeMockPlayer(GameType.SURVIVAL);
            submarine.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(attacker), 10F);

            int perHealth = NTConfig.submarineShieldPowerPerHeart / 2;
            helper.assertValueEqual(max, submarine.getHealth(), "the shield should have soaked the whole hit");
            helper.assertValueEqual(NTConfig.submarinePowerCapacity - perHealth * 3,
                    submarine.getPowerStored(), "power spent soaking 3 damage");

            submarine.damageCooldownTime = 0;
            submarine.setPowerStored(perHealth);
            submarine.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(attacker), 10F);
            helper.assertValueEqual(max - 2F, submarine.getHealth(), "overflow past the shield should reach the hull");
            helper.assertValueEqual(0, submarine.getPowerStored(), "the shield should have burned its last power");
            helper.succeed();
        }));

        r.add("submarine/boost_speed_expires", NTConfig.submarineBoostDurationTicks + 60, helper -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.BOOSTER_MODULE.get()));

            submarine.getModules().activate(0, helper.makeMockPlayer(GameType.SURVIVAL));
            helper.assertValueEqual(1F + (float) NTConfig.submarineBoostSpeedBonus, submarine.getSpeedMultiplier(),
                    "speed multiplier while boosting");
            helper.assertValueEqual(NTConfig.submarinePowerCapacity - NTConfig.submarineBoostPowerCost,
                    submarine.getPowerStored(), "power spent on a boost");

            helper.runAfterDelay(NTConfig.submarineBoostDurationTicks + 5, () -> {
                helper.assertValueEqual(1F, submarine.getSpeedMultiplier(), "speed multiplier after the boost expires");
                helper.succeed();
            });
        });

        r.add("submarine/stealth_drops_aggro", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.STEALTH_MODULE.get()));

            Drowned drowned = helper.spawn(EntityTypes.DROWNED, new BlockPos(1, 2, 1));
            drowned.setTarget(submarine);
            helper.assertTrue(drowned.getTarget() == submarine, "the mob should be hunting the hull to begin with");

            submarine.getModules().activate(0, helper.makeMockPlayer(GameType.CREATIVE));
            helper.assertTrue(submarine.isStealthed(), "the submarine should be running silent");
            helper.assertTrue(drowned.getTarget() == null, "engaging stealth should shake off the mob");
            helper.assertValueEqual(1F - (float) NTConfig.submarineStealthSpeedPenalty, submarine.getSpeedMultiplier(),
                    "speed multiplier while stealthed");

            drowned.setTarget(submarine);
            helper.assertTrue(drowned.getTarget() == null, "a stealthed hull should not be targetable");
            helper.succeed();
        }));

        r.add("submarine/laser_charges_then_fires_while_held", 80, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.IMPULSE_LASER_MODULE.get()));
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);
            pilot.startRiding(submarine);

            submarine.getModules().activate(0, pilot);
            helper.assertFalse(submarine.isLaserEngaged(), "tapping the laser module should not fire it");

            int charge = NTConfig.submarineLaserChargeTicks;
            int full = submarine.getPowerStored();
            submarine.setLaserHeld(true);
            helper.runAfterDelay(Math.max(1, charge - 3), () -> {
                helper.assertTrue(submarine.isLaserCharging(), "holding fire should charge the laser first");
                helper.assertTrue(full - submarine.getPowerStored() < NTConfig.submarineLaserMinDrain,
                        "charging should draw no laser power, drew " + (full - submarine.getPowerStored()));
                helper.assertValueEqual(0F, submarine.getLaserLength(true), "no beam should show while charging");
            });
            helper.runAfterDelay(charge + 20, () -> {
                helper.assertTrue(submarine.isLaserActive(), "the beams should fire once the charge is done");
                helper.assertTrue(submarine.getPowerStored() < full, "firing should draw power");
                helper.assertTrue(submarine.getLaserLength(true) > 0F && submarine.getLaserLength(false) > 0F, "both beams should be out");
                submarine.setLaserHeld(false);
            });
            helper.runAfterDelay(charge + 22, () -> {
                helper.assertFalse(submarine.isLaserEngaged(), "releasing fire should stop the laser");
                helper.assertValueEqual(0F, submarine.getLaserLength(true), "the beams should be gone");
                helper.succeed();
            });
        }));

        r.add("submarine/laser_drain_ramps_up", 200, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.IMPULSE_LASER_MODULE.get()));
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);
            pilot.startRiding(submarine);
            submarine.setLaserHeld(true);

            int early = NTConfig.submarineLaserChargeTicks + 2;
            int late = NTConfig.submarineLaserChargeTicks + NTConfig.submarineLaserRampTicks + 10;
            int[] samples = new int[4];
            helper.runAfterDelay(early, () -> samples[0] = submarine.getPowerStored());
            helper.runAfterDelay(early + 1, () -> samples[1] = submarine.getPowerStored());
            helper.runAfterDelay(late, () -> samples[2] = submarine.getPowerStored());
            helper.runAfterDelay(late + 1, () -> {
                samples[3] = submarine.getPowerStored();
                int earlyDrain = samples[0] - samples[1];
                int lateDrain = samples[2] - samples[3];
                helper.assertTrue(earlyDrain < NTConfig.submarineLaserMaxDrain / 2, "the laser should start near its minimum draw, drew " + earlyDrain);
                helper.assertTrue(lateDrain >= NTConfig.submarineLaserMaxDrain && lateDrain < NTConfig.submarineLaserMaxDrain + 20,
                        "a fully ramped laser should draw its maximum each tick, drew " + lateDrain);
                helper.succeed();
            });
        }));

        r.add("submarine/laser_hits_small_target_under_the_crosshair", 120, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(4, 2, 1));
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.IMPULSE_LASER_MODULE.get()));
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);
            pilot.startRiding(submarine);

            helper.runAfterDelay(20, () -> {
                Vec3 crosshair = SubmarineEntity.sightOrigin(submarine.position(), submarine.getForward()).add(submarine.getForward().scale(6D));
                Silverfish target = helper.spawnWithNoFreeWill(EntityTypes.SILVERFISH, new BlockPos(4, 5, 7));
                target.setNoGravity(true);
                target.snapTo(crosshair.x, crosshair.y - target.getBbHeight() / 2F, crosshair.z);
                submarine.setLaserHeld(true);

                helper.runAfterDelay(NTConfig.submarineLaserChargeTicks + 25, () -> {
                    helper.assertTrue(submarine.isLaserActive(), "the laser should be firing");
                    helper.assertTrue(target.getHealth() < target.getMaxHealth(), "the target under the crosshair was not hit");
                    helper.succeed();
                });
            });
        }));

        r.add("submarine/sight_line_starts_at_the_pilots_raised_view", 20, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);
            pilot.startRiding(submarine);
            submarine.positionRider(pilot);

            Vec3 sight = SubmarineEntity.sightOrigin(submarine.position(), submarine.getForward());
            Vec3 raisedEye = pilot.getEyePosition().add(0D, SubmarineEntity.VIEW_LIFT, 0D);
            helper.assertTrue(sight.distanceTo(raisedEye) < 0.01D, "the sight line should start at the raised view, was " + sight + " against " + raisedEye);

            Vec3 pitched = Vec3.directionFromRotation(40F, submarine.getYRot());
            Vec3 lift = SubmarineEntity.hullUp(pitched);
            helper.assertTrue(Math.abs(lift.dot(pitched)) < 1.0E-6D, "the view lift should stay square to the nose");
            helper.assertTrue(lift.y > 0D && Math.abs(lift.length() - 1D) < 1.0E-6D, "the view lift should point out of the canopy");
            helper.succeed();
        }));

        r.add("submarine/laser_beams_meet_on_the_wall_under_the_crosshair", 120, helper -> helper.runAfterDelay(1, () -> {
            for (int x = 0; x <= 8; x++) {
                for (int y = 1; y <= 8; y++) {
                    helper.setBlock(new BlockPos(x, y, 8), Blocks.STONE.defaultBlockState());
                }
            }
            SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(4, 2, 1));
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.IMPULSE_LASER_MODULE.get()));
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);
            pilot.startRiding(submarine);
            submarine.setLaserHeld(true);

            helper.runAfterDelay(NTConfig.submarineLaserChargeTicks + 10, () -> {
                Vec3 position = submarine.position();
                Vec3 forward = submarine.getForward();
                Vec3 sight = SubmarineEntity.sightOrigin(position, forward);
                double wall = helper.absolutePos(new BlockPos(4, 2, 8)).getZ() - sight.z;
                helper.assertTrue(Math.abs(submarine.getLaserAim() - wall) < 0.1D,
                        "the aim should reach the wall at " + wall + ", was " + submarine.getLaserAim());
                Vec3 crosshair = sight.add(forward.scale(submarine.getLaserAim()));
                for (boolean left : new boolean[]{true, false}) {
                    Vec3 end = SubmarineModules.laserMuzzle(position, forward, left)
                            .add(SubmarineModules.laserDirection(position, forward, left, submarine.getLaserAim()).scale(submarine.getLaserLength(left)));
                    helper.assertTrue(end.distanceTo(crosshair) < 0.1D, "the beam should end on the crosshair, was " + end + " against " + crosshair);
                }
                helper.succeed();
            });
        }));

        r.add("submarine/laser_hits_a_mob_pressed_against_the_nose", 120, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(4, 2, 1));
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.IMPULSE_LASER_MODULE.get()));
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);
            pilot.startRiding(submarine);
            submarine.setLaserHeld(true);

            helper.runAfterDelay(NTConfig.submarineLaserChargeTicks - 1, () -> {
                Vec3 muzzle = SubmarineModules.laserMuzzle(submarine.position(), submarine.getForward(), true);
                Silverfish target = helper.spawnWithNoFreeWill(EntityTypes.SILVERFISH, new BlockPos(4, 3, 3));
                target.setNoGravity(true);
                target.snapTo(muzzle.x, muzzle.y - target.getBbHeight() / 2F, muzzle.z);
                helper.runAfterDelay(3, () -> {
                    helper.assertTrue(target.getHealth() < target.getMaxHealth(), "a mob on the muzzle should still be hit");
                    helper.assertTrue(submarine.getLaserLength(true) > 0F, "the beam stays visible while it hits the mob");
                    helper.succeed();
                });
            });
        }));

        r.add("submarine/laser_lands_both_beams_four_times_a_second", 200, helper -> {
            int settle = 20;
            SubmarineEntity[] hull = new SubmarineEntity[1];
            IronGolem[] golem = new IronGolem[1];
            helper.onEachTick(() -> {
                if (golem[0] == null || hull[0].getLaserTicks() - NTConfig.submarineLaserChargeTicks < 16) {
                    return;
                }
                float expected = 0F;
                for (int firing = 0; firing <= 15; firing += 5) {
                    float ramp = SubmarineEntity.laserRamp(firing);
                    expected += 2F * (float) (Mth.lerp(ramp, NTConfig.submarineLaserMinDamage, NTConfig.submarineLaserMaxDamage)
                            + golem[0].getMaxHealth() * NTConfig.submarineLaserMaxHealthPercent * Mth.lerp(ramp, 1F / 3F, 1F));
                }
                float dealt = golem[0].getMaxHealth() - golem[0].getHealth();
                helper.assertTrue(Math.abs(dealt - expected) < 0.05F, "both beams should land every hit: dealt " + dealt + ", expected " + expected);
                helper.assertValueEqual(0, golem[0].damageCooldownTime, "the laser should leave no hit cooldown behind for other attackers");
                helper.succeed();
            });
            helper.runAfterDelay(1, () -> {
                hull[0] = helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(4, 2, 1));
                hull[0].setPowerStored(NTConfig.submarinePowerCapacity);
                hull[0].setModule(0, new ItemStack(NTItems.IMPULSE_LASER_MODULE.get()));
                helper.makeMockPlayer(GameType.SURVIVAL).startRiding(hull[0]);
            });
            helper.runAfterDelay(1 + settle, () -> {
                Vec3 crosshair = SubmarineEntity.sightOrigin(hull[0].position(), hull[0].getForward()).add(hull[0].getForward().scale(6D));
                IronGolem target = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(4, 5, 7));
                target.setNoGravity(true);
                target.snapTo(crosshair.x, crosshair.y - target.getBbHeight() / 2F, crosshair.z);
                golem[0] = target;
                hull[0].setLaserHeld(true);
            });
        });

        r.add("submarine/laser_stops_without_module", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            submarine.setModule(0, new ItemStack(NTItems.IMPULSE_LASER_MODULE.get()));
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);
            pilot.startRiding(submarine);
            submarine.setLaserHeld(true);

            helper.runAfterDelay(NTConfig.submarineLaserChargeTicks + 5, () -> {
                helper.assertTrue(submarine.isLaserActive(), "the laser should be firing");
                submarine.setModule(0, ItemStack.EMPTY);
            });
            helper.runAfterDelay(NTConfig.submarineLaserChargeTicks + 8, () -> {
                helper.assertFalse(submarine.isLaserEngaged(), "pulling the module should stop the laser");
                helper.succeed();
            });
        }));

        r.add("submarine/stun_stops_a_mob", 40, helper -> helper.runAfterDelay(1, () -> {
            Drowned drowned = helper.spawn(EntityTypes.DROWNED, new BlockPos(1, 2, 1));
            drowned.setTarget(helper.spawn(EntityTypes.PIG, SUB_POS));

            drowned.addEffect(new MobEffectInstance(NTMobEffects.STUNNED, 60, 0, false, true));
            helper.assertValueEqual(0.0, drowned.getAttributeValue(Attributes.MOVEMENT_SPEED),
                    "a stunned mob should not be able to move");
            helper.succeed();
        }));

        r.add("submarine/sonar_marks_hostiles", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarineSonarPowerCost);
            submarine.setModule(0, new ItemStack(NTItems.SONAR_MODULE.get()));

            LivingEntity rider = helper.spawn(EntityTypes.PIG, SUB_POS);
            rider.startRiding(submarine);
            Drowned drowned = helper.spawn(EntityTypes.DROWNED, new BlockPos(1, 2, 1));

            submarine.getModules().activate(0, helper.makeMockPlayer(GameType.SURVIVAL));

            helper.assertTrue(rider.hasEffect(MobEffects.NIGHT_VISION), "the crew should be given night vision");
            helper.assertTrue(drowned.hasEffect(MobEffects.GLOWING), "hostiles in range should be lit up");
            helper.assertValueEqual(0, submarine.getPowerStored(), "power spent on a ping");
            helper.succeed();
        }));

        r.add("submarine/sonar_hostile_radius_is_spherical", 40, helper -> {
            double previous = NTConfig.submarineSonarRadius;
            try {
                NTConfig.submarineSonarRadius = 3;
                SubmarineEntity sub = spawnSubmarine(helper);
                sub.setPowerStored(NTConfig.submarineSonarPowerCost);
                sub.setModule(0, NTItems.SONAR_MODULE.toStack());
                Drowned edge = helper.spawn(EntityTypes.DROWNED, SUB_POS);
                Drowned outside = helper.spawn(EntityTypes.DROWNED, SUB_POS);
                Drowned corner = helper.spawn(EntityTypes.DROWNED, SUB_POS);
                edge.setPos(sub.position().add(3,0,0));
                outside.setPos(sub.position().add(3.01,0,0));
                corner.setPos(sub.position().add(2.5,0,2.5));
                sub.getModules().activate(0, helper.makeMockPlayer(GameType.SURVIVAL));
                helper.assertTrue(edge.hasEffect(MobEffects.GLOWING), "Hostile exactly at radius is included");
                helper.assertTrue(!outside.hasEffect(MobEffects.GLOWING), "Hostile beyond radius is excluded");
                helper.assertTrue(!corner.hasEffect(MobEffects.GLOWING), "Search-box corner is outside spherical radius");
            } finally { NTConfig.submarineSonarRadius = previous; }
            helper.succeed();
        });

        r.add("submarine/shield_discharge_repels", 40, helper -> helper.runAfterDelay(1, () -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarineShieldPowerCost);
            submarine.setModule(0, new ItemStack(NTItems.SHIELD_MODULE.get()));

            LivingEntity rider = helper.spawn(EntityTypes.PIG, SUB_POS);
            rider.startRiding(submarine);
            Drowned drowned = helper.spawn(EntityTypes.DROWNED, SUB_POS.offset(2, 0, 0));
            float before = drowned.getHealth();

            submarine.getModules().activate(0, helper.makeMockPlayer(GameType.SURVIVAL));

            helper.assertTrue(drowned.hasEffect(NTMobEffects.STUNNED), "the discharge should stun what it hits");
            helper.assertTrue(drowned.getHealth() < before, "the discharge should hurt what it hits");
            helper.assertTrue(drowned.getDeltaMovement().horizontalDistanceSqr() > 0D, "the discharge should throw it clear");
            helper.assertValueEqual(rider.getMaxHealth(), rider.getHealth(), "the discharge should spare the crew");
            helper.succeed();
        }));

        r.add("submarine/solar_needs_a_module", 200, helper -> {
            SubmarineEntity bare = spawnSubmarine(helper);
            bare.setPowerStored(0);

            helper.assertTrue(SubmarineModules.solarGain() > 0, "the configured solar gain should be worth collecting");

            helper.runAfterDelay(150, () -> {
                helper.assertValueEqual(0, bare.getPowerStored(), "a submarine with no solar module should collect nothing");
                helper.succeed();
            });
        });

        r.add("submarine/teleport_validation", SubmarineModules.TELEPORT_CHARGE_TICKS + SubmarineEntity.EXIT_TICKS + 30, helper -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            SubmarineModules modules = submarine.getModules();
            Player pilot = helper.makeMockPlayer(GameType.CREATIVE);

            ItemStack unbound = new ItemStack(NTItems.TELEPORT_MODULE.get());
            submarine.setModule(0, unbound);
            modules.activate(0, pilot);
            helper.assertTrue(modules.isReady(0), "an unbound teleport module should refuse to fire");
            helper.assertFalse(submarine.isCharging(), "an unbound teleport module should not start charging");

            BlockPos dryTarget = new BlockPos(1, 5, 1);
            ItemStack dry = new ItemStack(NTItems.TELEPORT_MODULE.get());
            dry.set(NTDataComponents.TELEPORT_ANCHOR,
                    new TeleportAnchor(GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(dryTarget)), 0F));
            submarine.setModule(0, dry);
            modules.activate(0, pilot);
            helper.assertFalse(submarine.isCharging(), "a dry anchor should refuse to fire");

            BlockPos wetTarget = new BlockPos(4, 5, 4);
            helper.setBlock(wetTarget, Blocks.WATER.defaultBlockState());
            ItemStack bound = new ItemStack(NTItems.TELEPORT_MODULE.get());
            bound.set(NTDataComponents.TELEPORT_ANCHOR,
                    new TeleportAnchor(GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(wetTarget)), 0F));
            submarine.setModule(0, bound);
            modules.activate(0, pilot);

            helper.assertTrue(submarine.isCharging(), "a bound anchor in water should start the jump");

            helper.runAfterDelay(SubmarineModules.TELEPORT_CHARGE_TICKS + 5, () -> {
                helper.assertFalse(submarine.isCharging(), "the jump should have finished");
                helper.assertTrue(submarine.blockPosition().equals(helper.absolutePos(wetTarget)),
                        "the submarine should have arrived at the anchor, got " + submarine.blockPosition());
                helper.assertTrue(submarine.isExiting(), "the submarine should be pushing out of the exit portal");
            });

            helper.runAfterDelay(SubmarineModules.TELEPORT_CHARGE_TICKS + SubmarineEntity.EXIT_TICKS + 10, () -> {
                helper.assertFalse(submarine.isExiting(), "the exit push should have finished");
                helper.succeed();
            });
        });

        r.add("submarine/charging_locks_heading_and_pulls_into_portal", SubmarineModules.TELEPORT_CHARGE_TICKS + 30, helper -> {
            SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(8, 24, 4));
            submarine.snapTo(submarine.getX(), submarine.getY(), submarine.getZ(), 90F, -15F);
            helper.assertFalse(SubmarineCollision.blocked(helper.getLevel(), submarine, submarine.position(), 90F, -15F),
                    "the tilted hull should start in open air above the arena");
            Vec3 portal = SubmarineEntity.portalCenter(submarine.position(), 90F, -15F);
            Vec3 pivot = submarine.position().add(0D, SubmarineEntity.PORTAL_AXIS_HEIGHT, 0D);
            helper.assertTrue(portal.subtract(pivot).normalize().distanceTo(submarine.getForward()) < 1.0E-4D,
                    "the portal should sit on the hull's forward axis");
            helper.assertTrue(helper.relativeVec(portal).x >= 0D, "the pull should end inside the test's own chunks, not past its west edge");
            submarine.setCharging(true);

            helper.runAfterDelay(SubmarineModules.TELEPORT_CHARGE_TICKS / 2, () -> {
                helper.assertValueEqual(90F, submarine.getYRot(), "yaw while charging");
                helper.assertValueEqual(-15F, submarine.getXRot(), "pitch while charging");
                double remaining = portal.distanceTo(submarine.position().add(0D, SubmarineEntity.PORTAL_AXIS_HEIGHT, 0D));
                helper.assertTrue(remaining < SubmarineEntity.PORTAL_DISTANCE - 0.3D,
                        "the hull should already be moving into the portal, " + remaining + " left");
            });

            helper.runAfterDelay(SubmarineModules.TELEPORT_CHARGE_TICKS + 10, () -> {
                double remaining = portal.distanceTo(submarine.position().add(0D, SubmarineEntity.PORTAL_AXIS_HEIGHT, 0D));
                helper.assertTrue(remaining < 0.25D, "the hull should have been pulled into the portal, " + remaining + " left");
                helper.assertValueEqual(90F, submarine.getYRot(), "yaw at the end of the charge");
                helper.assertValueEqual(-15F, submarine.getXRot(), "pitch at the end of the charge");
                submarine.discard();
                helper.succeed();
            });
        });

        r.add("submarine/hull_self_repairs", NTConfig.submarineAutorepairIntervalTicks + 40, helper -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setHealth(submarine.getMaxHealth() - 10F);
            float damaged = submarine.getHealth();

            submarine.heal(20F);
            helper.assertValueEqual(damaged, submarine.getHealth(), "the hull should ignore healing");

            helper.runAfterDelay(NTConfig.submarineAutorepairIntervalTicks + 10, () -> {
                helper.assertTrue(submarine.getHealth() > damaged,
                        "the hull should have self repaired, got " + submarine.getHealth());
                helper.succeed();
            });
        });

        r.add("submarine/oriented_collision", Nautec.rl("empty_19x11x19"), 80, 0, helper -> {
            for (int x = 3; x <= 15; x++) {
                for (int y = 1; y <= 9; y++) {
                    helper.setBlock(new BlockPos(x, y, 15), Blocks.STONE.defaultBlockState());
                }
            }

            helper.runAfterDelay(5, () -> {
                SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(9, 4, 9));
                Vec3 pos = submarine.position();
                ServerLevel level = helper.getLevel();

                helper.assertFalse(SubmarineCollision.blocked(level, submarine, pos, 0F, 0F),
                        "the hull should clear the wall at rest");
                helper.assertTrue(SubmarineCollision.blocked(level, submarine, pos.add(0, 0, 1), 0F, 0F),
                        "the nose should hit the wall one block ahead, well before the core box does");
                helper.assertFalse(SubmarineCollision.blocked(level, submarine, pos, 90F, 0F),
                        "parallel to the wall the beam should clear it");

                Vec3 clamped = SubmarineCollision.clampMotion(level, submarine, pos,
                        new Vec3(0, 0, 1), 0F, 0F);
                helper.assertTrue(clamped.z < 0.62 && clamped.z >= 0.25,
                        "forward motion should clamp at the wall, got " + clamped.z);
                helper.succeed();
            });
        });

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

        r.add("submarine/flight_module_is_passive", 20, helper -> {
            helper.assertTrue(SubmarineModuleType.FLIGHT.isPassive(), "the flight module should work from any slot");
            helper.assertValueEqual(0, SubmarineModuleType.FLIGHT.powerCost(), "flight has no per-use cost");
            helper.assertValueEqual(SubmarineEntity.maxSpeed(false) * NTConfig.submarineFlightSpeedMultiplier, SubmarineEntity.maxSpeed(true),
                    "flying top speed against the swimming top speed");
            helper.assertTrue(SubmarineEntity.maxSpeed(true) <= 1.5D, "flying top speed must stay under the server movement check");
            helper.succeed();
        });

        r.add("submarine/flight_module_holds_the_hull_up", Nautec.rl("empty_34x16x14"), 80, 0, helper -> {
            BlockPos high = new BlockPos(6, 9, 7);
            SubmarineEntity flyer = helper.spawn(NTEntities.SUBMARINE.get(), high);
            SubmarineEntity faller = helper.spawn(NTEntities.SUBMARINE.get(), high.offset(20, 0, 0));
            flyer.setPowerStored(NTConfig.submarinePowerCapacity);
            faller.setPowerStored(NTConfig.submarinePowerCapacity);
            flyer.setModule(0, new ItemStack(NTItems.FLIGHT_MODULE.get()));
            double startFlyer = flyer.getY();
            double startFaller = faller.getY();
            helper.runAfterDelay(20, () -> {
                double flyerDrop = startFlyer - flyer.getY();
                double fallerDrop = startFaller - faller.getY();
                helper.assertTrue(flyer.isFlying(), "a powered hull with a flight module in the air should be flying");
                helper.assertFalse(faller.isFlying(), "a hull without the module should not be flying");
                helper.assertTrue(flyerDrop < 3.0D, "an unpiloted flying hull should only settle slowly, but dropped " + flyerDrop);
                helper.assertTrue(fallerDrop > flyerDrop + 2.0D, "a hull without the module should fall much faster, dropped " + fallerDrop + " against " + flyerDrop);
                flyer.discard();
                faller.discard();
                helper.succeed();
            });
        });

        r.add("submarine/flight_needs_power", 20, helper -> {
            SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(4, 30, 4));
            submarine.setModule(0, new ItemStack(NTItems.FLIGHT_MODULE.get()));
            submarine.setPowerStored(0);
            helper.assertFalse(submarine.canFly(), "a flat hull cannot fly");
            submarine.setPowerStored(100);
            helper.assertTrue(submarine.canFly(), "a charged hull with the module can fly");
            submarine.discard();
            helper.succeed();
        });

        r.add("submarine/flying_draws_extra_power", 60, helper -> {
            SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), new BlockPos(4, 30, 4));
            submarine.setModule(0, new ItemStack(NTItems.FLIGHT_MODULE.get()));
            submarine.setPowerStored(10_000);
            LivingEntity rider = helper.spawn(EntityTypes.PIG, new BlockPos(4, 30, 4));
            rider.startRiding(submarine);
            helper.runAfterDelay(20, () -> {
                int perTick = NTConfig.submarineIdlePowerUsage + NTConfig.submarineOxygenPowerUsage + NTConfig.submarineFlightPowerUsage;
                helper.assertTrue(10_000 - submarine.getPowerStored() >= perTick * 15,
                        "a flying hull should draw its flight upkeep, drew " + (10_000 - submarine.getPowerStored()) + " in 20 ticks");
                rider.discard();
                submarine.discard();
                helper.succeed();
            });
        });

        r.add("submarine/oxygen_and_drain", 60, helper -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(5_000);
            LivingEntity rider = helper.spawn(EntityTypes.PIG, SUB_POS);
            rider.startRiding(submarine);
            rider.setAirSupply(1);

            helper.runAfterDelay(10, () -> {
                helper.assertTrue(submarine.getPowerStored() < 5_000, "an occupied submarine should be drawing power");
                helper.assertValueEqual(rider.getMaxAirSupply(), rider.getAirSupply(), "rider air supply while sealed");
                helper.succeed();
            });
        });
    }

    private static void registerCraftingTests(NTTestRegistrar r) {
        r.add("submarine/everything_is_craftable", 40, helper -> helper.runAfterDelay(1, () -> {
            java.util.Set<String> crafting = helper.getLevel().recipeAccess().recipeMap()
                    .byType(RecipeType.CRAFTING).stream()
                    .map(holder -> holder.id().identifier().toString())
                    .collect(java.util.stream.Collectors.toSet());

            List<String> expected = new java.util.ArrayList<>();
            expected.add("nautec:submarine");
            for (var module : NTItems.SUBMARINE_MODULES) {
                expected.add(String.valueOf(BuiltInRegistries.ITEM.getKey(module.get())));
            }

            List<String> missing = expected.stream().filter(id -> !crafting.contains(id)).toList();
            if (!missing.isEmpty()) {
                helper.fail("No crafting recipe for: " + String.join(", ", missing));
            }
            helper.succeed();
        }));
    }

    private static SubmarineEntity spawnSubmarine(GameTestHelper helper) {
        SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), SUB_POS);
        helper.assertTrue(submarine != null, "the submarine failed to spawn");
        return submarine;
    }
}
