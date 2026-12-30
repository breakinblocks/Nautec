package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.content.entities.SubmarineEntity;
import com.breakinblocks.nautec.content.entities.submarine.SubmarineModules;
import com.breakinblocks.nautec.content.recipes.ItemEtchingRecipe;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.components.TeleportAnchor;
import com.breakinblocks.nautec.events.helper.ItemEtching;
import com.breakinblocks.nautec.registries.NTEntities;
import com.breakinblocks.nautec.registries.NTFluids;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class NavalFishingFixTests {
    private static final BlockPos SUB_POS = new BlockPos(4, 2, 4);

    private NavalFishingFixTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("naval_fix/blocked_teleport_refunds_power_and_cooldown", SubmarineModules.TELEPORT_CHARGE_TICKS + 40, helper -> {
            SubmarineEntity submarine = spawnSubmarine(helper);
            submarine.setPowerStored(NTConfig.submarinePowerCapacity);
            SubmarineModules modules = submarine.getModules();
            Player pilot = helper.makeMockPlayer(GameType.SURVIVAL);

            BlockPos target = new BlockPos(4, 5, 4);
            helper.setBlock(target, Blocks.WATER.defaultBlockState());
            ItemStack bound = new ItemStack(NTItems.TELEPORT_MODULE.get());
            bound.set(NTDataComponents.TELEPORT_ANCHOR,
                    new TeleportAnchor(GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(target)), 0F));
            submarine.setModule(0, bound);

            modules.activate(0, pilot);
            helper.assertTrue(submarine.isCharging(), "a bound anchor in water should start the jump");
            helper.assertValueEqual(NTConfig.submarinePowerCapacity - NTConfig.submarineTeleportPowerCost,
                    submarine.getPowerStored(), "power taken when the charge starts");
            helper.assertFalse(modules.isReady(0), "the module should be cooling while it charges");

            helper.setBlock(target, Blocks.STONE.defaultBlockState());

            helper.runAfterDelay(SubmarineModules.TELEPORT_CHARGE_TICKS + 5, () -> {
                helper.assertFalse(submarine.isCharging(), "the charge should have ended");
                helper.assertFalse(submarine.blockPosition().equals(helper.absolutePos(target)),
                        "the submarine jumped to a blocked anchor");
                helper.assertValueEqual(NTConfig.submarinePowerCapacity, submarine.getPowerStored(),
                        "power after a teleport that did not happen");
                helper.assertTrue(modules.isReady(0), "a teleport that did not happen should not start the cooldown");
                helper.succeed();
            });
        });

        r.add("naval_fix/etching_consumes_the_acid_not_the_floor", 40, 1, helper -> {
            ServerLevel level = helper.getLevel();
            BlockPos acid = acidPit(helper);
            BlockPos floor = acid.below();
            Optional<ItemEtchingRecipe> recipe = gearRecipe(level);
            if (recipe.isEmpty()) {
                helper.fail("No etching recipe for a rusty gear");
                return;
            }

            ItemEntity item = restingItem(level, acid);
            helper.assertValueEqual(floor, item.getOnPos(), "the resting item should report the floor as its on-pos");

            ItemEtching.transformItem(item, recipe.get(), level, true);

            helper.assertTrue(level.getBlockState(floor).is(Blocks.STONE), "etching removed the floor under the acid");
            helper.assertTrue(level.getBlockState(acid).isAir(), "etching did not use up the acid the item was in");
            helper.succeed();
        });
    }

    private static SubmarineEntity spawnSubmarine(GameTestHelper helper) {
        SubmarineEntity submarine = helper.spawn(NTEntities.SUBMARINE.get(), SUB_POS);
        helper.assertTrue(submarine != null, "the submarine failed to spawn");
        return submarine;
    }

    private static BlockPos acidPit(GameTestHelper helper) {
        BlockPos acid = new BlockPos(4, 2, 4);
        helper.setBlock(acid.below(), Blocks.STONE.defaultBlockState());
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            helper.setBlock(acid.relative(direction), Blocks.STONE.defaultBlockState());
        }
        helper.setBlock(acid, NTFluids.ETCHING_ACID.getStillFluid().defaultFluidState().createLegacyBlock());
        return helper.absolutePos(acid);
    }

    private static ItemEntity restingItem(ServerLevel level, BlockPos acid) {
        ItemEntity item = new ItemEntity(level, acid.getX() + 0.5, acid.getY(), acid.getZ() + 0.5,
                new ItemStack(NTItems.RUSTY_GEAR.get()));
        item.setDeltaMovement(Vec3.ZERO);
        return item;
    }

    private static Optional<ItemEtchingRecipe> gearRecipe(ServerLevel level) {
        return level.recipeAccess()
                .getRecipeFor(ItemEtchingRecipe.Type.INSTANCE, new SingleRecipeInput(new ItemStack(NTItems.RUSTY_GEAR.get())), level)
                .map(RecipeHolder::value);
    }
}
