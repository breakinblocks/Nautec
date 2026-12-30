package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blockentities.generators.CombustionDynamoBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import com.breakinblocks.nautec.registries.NTFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public final class CombustionDynamoTests {
    private static final BlockPos POS = new BlockPos(4, 2, 4);

    private CombustionDynamoTests() {
    }

    private static CombustionDynamoBlockEntity dynamo(GameTestHelper helper) {
        helper.setBlock(POS, NTBlocks.COMBUSTION_DYNAMO.get());
        return helper.getBlockEntity(POS, CombustionDynamoBlockEntity.class);
    }

    private static void fuel(CombustionDynamoBlockEntity dynamo, int oil, int water) {
        dynamo.getFluidTank().fill(new FluidStack(NTFluids.OIL.getStillFluid(), oil));
        dynamo.getSecondaryFluidTank().fill(new FluidStack(Fluids.WATER, water));
    }

    private static void run(CombustionDynamoBlockEntity dynamo, int ticks) {
        for (int i = 0; i < ticks; i++) {
            dynamo.commonTick();
        }
    }

    public static void register(NTTestRegistrar r) {
        r.add("combustion_dynamo/needs_both_oil_and_water", 20, helper -> {
            CombustionDynamoBlockEntity dynamo = dynamo(helper);
            fuel(dynamo, 1000, 0);
            run(dynamo, 20);
            helper.assertValueEqual(dynamo.getStatus(), CombustionDynamoBlockEntity.Status.NO_WATER, "status without water");
            helper.assertValueEqual(dynamo.getEnergyStorage().getAmountAsInt(), 0, "no FE without water");
            helper.assertValueEqual(dynamo.getFluidTank().getFluidAmount(), 1000, "no oil burned without water");
            dynamo.getFluidTank().drain(1000);
            fuel(dynamo, 0, 1000);
            run(dynamo, 20);
            helper.assertValueEqual(dynamo.getStatus(), CombustionDynamoBlockEntity.Status.NO_OIL, "status without oil");
            helper.assertValueEqual(dynamo.getSecondaryFluidTank().getFluidAmount(), 1000, "no water used without oil");
            helper.succeed();
        });
    }
}
