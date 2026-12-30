package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blockentities.LaserCraftingMatrixBlockEntity;
import com.breakinblocks.nautec.content.recipes.LaserCraftingRecipe;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTItems;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public final class LaserCraftingMatrixTests {
    private static final BlockPos MATRIX = new BlockPos(4, 2, 4);

    private LaserCraftingMatrixTests() {
    }

    private static LaserCraftingMatrixBlockEntity place(NTGameTestHelper helper) {
        helper.setBlock(MATRIX, NTBlocks.LASER_CRAFTING_MATRIX.get());
        return helper.getBlockEntity(MATRIX, LaserCraftingMatrixBlockEntity.class);
    }

    private static void run(NTGameTestHelper helper, LaserCraftingMatrixBlockEntity matrix, int power, float purity, int ticks) {
        BlockPos origin = helper.absolutePos(MATRIX).above();
        for (int i = 0; i < ticks; i++) {
            matrix.receivePower(power, Direction.UP, origin);
            matrix.receiveNewPurity(purity, Direction.UP, origin);
            matrix.commonTick();
        }
    }

    private static int outputCount(LaserCraftingMatrixBlockEntity matrix, ItemStack wanted) {
        int count = 0;
        for (int slot = LaserCraftingMatrixBlockEntity.OUTPUT_START; slot < LaserCraftingMatrixBlockEntity.SLOTS; slot++) {
            ItemStack stack = matrix.getItemStackHandler().getStackInSlot(slot);
            if (ItemStack.isSameItem(stack, wanted)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static void register(NTTestRegistrar r) {
        r.add("laser_crafting_matrix/two_fluids_and_items_in_two_of_each_out", 20, helper -> {
            LaserCraftingMatrixBlockEntity matrix = place(helper);
            matrix.getItemStackHandler().setStackInSlot(0, new ItemStack(Items.STRUCTURE_VOID, 2));
            matrix.getItemStackHandler().setStackInSlot(2, new ItemStack(Items.BARRIER));
            matrix.inputTank(0).fill(new FluidStack(Fluids.LAVA, 1000));
            matrix.inputTank(1).fill(new FluidStack(Fluids.WATER, 1000));
            run(helper, matrix, 30, 1F, 12);
            helper.assertValueEqual(outputCount(matrix, new ItemStack(Items.BEDROCK)), 1, "bedrock out");
            helper.assertValueEqual(outputCount(matrix, new ItemStack(Items.COMMAND_BLOCK)), 2, "command blocks out");
            helper.assertValueEqual(matrix.inputTank(0).getFluidAmount(), 750, "lava left");
            helper.assertValueEqual(matrix.inputTank(1).getFluidAmount(), 500, "water left");
            helper.assertTrue(matrix.outputTank(0).getFluid().is(Fluids.LAVA) && matrix.outputTank(0).getFluidAmount() == 100, "first output tank holds 100 mB lava");
            helper.assertTrue(matrix.outputTank(1).getFluid().is(Fluids.WATER) && matrix.outputTank(1).getFluidAmount() == 200, "second output tank holds 200 mB water");
            helper.succeed();
        });

        r.add("laser_crafting_matrix/a_full_output_stops_the_machine", 20, helper -> {
            LaserCraftingMatrixBlockEntity matrix = place(helper);
            matrix.getItemStackHandler().setStackInSlot(0, new ItemStack(NTItems.AQUARINE_STEEL_COMPOUND.get(), 8));
            for (int slot = LaserCraftingMatrixBlockEntity.OUTPUT_START; slot < LaserCraftingMatrixBlockEntity.SLOTS; slot++) {
                matrix.getItemStackHandler().setStackInSlot(slot, new ItemStack(Items.COBBLESTONE, 64));
            }
            run(helper, matrix, 10, 0F, 40);
            helper.assertValueEqual(matrix.status(), LaserCraftingMatrixBlockEntity.Status.OUTPUT_FULL, "status with every output slot full");
            helper.assertValueEqual(matrix.getItemStackHandler().getStackInSlot(0).getCount(), 8, "compound untouched");
            helper.succeed();
        });

        r.add("laser_crafting_matrix/recipe_json_limits_hold", 20, helper -> {
            String tooMany = """
                    {"ingredients": [{"ingredient": {"item": "minecraft:stone"}}, {"ingredient": {"item": "minecraft:dirt"}},
                      {"ingredient": {"item": "minecraft:sand"}}, {"ingredient": {"item": "minecraft:gravel"}}],
                     "results": [{"id": "minecraft:stone"}], "power": 1, "duration": 1}""";
            String noOutput = """
                    {"ingredients": [{"ingredient": {"item": "minecraft:stone"}}], "power": 1, "duration": 1}""";
            String valid = """
                    {"ingredients": [{"ingredient": {"item": "minecraft:stone"}}], "results": [{"id": "minecraft:dirt"}], "power": 1, "duration": 1}""";
            helper.assertTrue(parse(helper, tooMany).isError(), "four item inputs are rejected");
            helper.assertTrue(parse(helper, noOutput).isError(), "a recipe with no output is rejected");
            helper.assertTrue(parse(helper, valid).isSuccess(), "a minimal recipe loads");
            helper.succeed();
        });
    }

    private static DataResult<LaserCraftingRecipe> parse(NTGameTestHelper helper, String json) {
        return LaserCraftingRecipe.Serializer.INSTANCE.codec().codec()
                .parse(helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE), JsonParser.parseString(json));
    }
}
