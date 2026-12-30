package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.capabilities.NTCapabilities;
import com.breakinblocks.nautec.capabilities.power.IPowerStorage;
import com.breakinblocks.nautec.content.blockentities.multiblock.controller.DrainBlockEntity;
import com.breakinblocks.nautec.content.blockentities.MixerBlockEntity;
import com.breakinblocks.nautec.content.menus.MixerMenu;
import com.breakinblocks.nautec.content.menus.RecipeTransfer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.crafting.Ingredient;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTMultiblocks;
import com.breakinblocks.nautec.utils.MultiblockHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public final class MachineFixTests {
    private static final BlockPos CENTRE = new BlockPos(4, 1, 4);

    private MachineFixTests() {
    }

    private static IPowerStorage power(GameTestHelper helper, ItemStack stack) {
        IPowerStorage storage = stack.getCapability(NTCapabilities.PowerStorage.ITEM);
        if (storage == null) {
            throw helper.assertionException(stack + " has no power capability");
        }
        return storage;
    }

    private static void placeDrain(GameTestHelper helper) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Block block = (dx == 0 && dz == 0) ? NTBlocks.DRAIN.get() : NTBlocks.DRAIN_WALL.get();
                helper.setBlock(CENTRE.offset(dx, 0, dz), block);
            }
        }
    }

    private static boolean formDrain(GameTestHelper helper) {
        return MultiblockHelper.form(NTMultiblocks.DRAIN.get(), helper.absolutePos(CENTRE), helper.getLevel());
    }

    public static void register(NTTestRegistrar r) {
        r.add("machinefix/recipe_transfer_fills_machine_inputs", 10, helper -> {
            BlockPos mixerPos = new BlockPos(2, 1, 2);
            helper.setBlock(mixerPos, NTBlocks.MIXER.get());
            MixerBlockEntity mixer = helper.getBlockEntity(mixerPos, MixerBlockEntity.class);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            Inventory inventory = player.getInventory();
            inventory.setItem(0, new ItemStack(Items.COPPER_INGOT, 40));
            inventory.setItem(1, new ItemStack(Items.REDSTONE, 3));
            inventory.setItem(2, new ItemStack(Items.REDSTONE, 3));
            MixerMenu menu = new MixerMenu(1, inventory, mixer);
            mixer.getItemStackHandler().setStackInSlot(1, new ItemStack(Items.DIRT, 5));
            List<RecipeTransfer.Entry> entries = List.of(
                    new RecipeTransfer.Entry(0, Ingredient.of(Items.COPPER_INGOT), 4),
                    new RecipeTransfer.Entry(1, Ingredient.of(Items.REDSTONE), 2));
            helper.assertValueEqual(RecipeTransfer.transfer(player, menu, mixer, entries, false), 1, "one click moves one set");
            helper.assertValueEqual(mixer.getItemStackHandler().getStackInSlot(0).getCount(), 4, "copper moved at the recipe count");
            helper.assertTrue(mixer.getItemStackHandler().getStackInSlot(1).is(Items.REDSTONE), "the wrong item made way for redstone");
            helper.assertValueEqual(inventory.countItem(Items.DIRT), 5, "the displaced dirt went back to the player");
            helper.assertValueEqual(RecipeTransfer.transfer(player, menu, mixer, entries, true), 2, "a max transfer stops when redstone runs out");
            helper.assertValueEqual(mixer.getItemStackHandler().getStackInSlot(1).getCount(), 6, "every redstone was moved in");
            helper.assertValueEqual(mixer.getItemStackHandler().getStackInSlot(0).getCount(), 12, "copper kept to complete sets");
            helper.assertValueEqual(inventory.countItem(Items.COPPER_INGOT), 28, "the rest of the copper stayed with the player");
            RecipeTransfer.Plan missing = RecipeTransfer.plan(player, menu, mixer, entries, false);
            helper.assertTrue(missing != null && missing.sets() == 0 && missing.missing()[1] && !missing.missing()[0], "the plan names the missing ingredient");
            helper.assertValueEqual(RecipeTransfer.transfer(player, menu, mixer,
                    List.of(new RecipeTransfer.Entry(MixerBlockEntity.OUTPUT_SLOT, Ingredient.of(Items.COPPER_INGOT), 1)), false), 0, "the output slot never takes a transfer");
            helper.assertValueEqual(RecipeTransfer.transfer(player, menu, mixer, List.of(
                    new RecipeTransfer.Entry(2, Ingredient.of(Items.COPPER_INGOT), 1),
                    new RecipeTransfer.Entry(2, Ingredient.of(Items.COPPER_INGOT), 1)), false), 0, "two entries for one slot are refused");
            helper.succeed();
        });

        r.add("machinefix/drain_bucket_needs_a_full_bucket", 60, helper -> {
            placeDrain(helper);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(formDrain(helper), "Drain multiblock should form");
                DrainBlockEntity drain = helper.getBlockEntity(CENTRE, DrainBlockEntity.class);
                Player player = helper.makeMockPlayer(GameType.SURVIVAL);

                drain.getFluidTank().setFluid(FluidStack.EMPTY);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
                helper.useBlock(CENTRE, player);
                helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "An empty drain should leave the bucket empty");
                helper.assertFalse(player.getInventory().contains(stack -> stack.is(Items.WATER_BUCKET)),
                        "An empty drain handed out a filled bucket");

                drain.getFluidTank().setFluid(new FluidStack(Fluids.WATER, 500));
                helper.useBlock(CENTRE, player);
                helper.assertValueEqual(500, drain.getFluidTank().getFluidAmount(), "tank after a bucket click with 500 mB");
                helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "A half-bucket tank should leave the bucket empty");
                helper.assertFalse(player.getInventory().contains(stack -> stack.is(Items.WATER_BUCKET)),
                        "A 500 mB tank handed out a full bucket");

                drain.getFluidTank().setFluid(new FluidStack(Fluids.WATER, 1500));
                helper.useBlock(CENTRE, player);
                helper.assertValueEqual(500, drain.getFluidTank().getFluidAmount(), "tank after filling one bucket from 1500 mB");
                helper.assertTrue(player.getInventory().contains(stack -> stack.is(Items.WATER_BUCKET)),
                        "A tank with a full bucket of water should fill the bucket");
                helper.succeed();
            });
        });

        r.add("machinefix/drain_break_keeps_block_above", 60, helper -> {
            placeDrain(helper);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(formDrain(helper), "Drain multiblock should form");
                helper.setBlock(CENTRE.above(), Blocks.STONE.defaultBlockState());
                helper.setBlock(CENTRE.offset(1, 1, 0), Blocks.STONE.defaultBlockState());
                helper.getLevel().destroyBlock(helper.absolutePos(CENTRE), false);
            });
            helper.runAfterDelay(6, () -> {
                helper.assertTrue(helper.getBlockState(CENTRE.above()).is(Blocks.STONE),
                        "Breaking the drain removed the block above it");
                helper.assertTrue(helper.getBlockState(CENTRE.offset(1, 1, 0)).is(Blocks.STONE),
                        "Breaking the drain removed a block above its wall");
                helper.assertTrue(helper.getBlockState(CENTRE.offset(1, 0, 0)).is(NTBlocks.DRAIN_WALL.get()),
                        "The drain walls should be restored when the controller breaks");
                helper.succeed();
            });
        });
    }
}
