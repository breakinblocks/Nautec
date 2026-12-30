package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blockentities.fusion.FusionControllerBlockEntity;
import com.breakinblocks.nautec.content.blockentities.fusion.FusionPortBlockEntity;
import com.breakinblocks.nautec.content.blockentities.fusion.FusionStructure;
import com.breakinblocks.nautec.content.blockentities.fusion.LaserInjectorBlockEntity;
import com.breakinblocks.nautec.content.blocks.fusion.FusionControllerBlock;
import com.breakinblocks.nautec.content.blocks.fusion.LaserInjectorBlock;
import com.breakinblocks.nautec.content.blocks.multiblock.semi.PrismarineCrystalBlock;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

public final class FusionPlantTests {
    private static final BlockPos CORE = new BlockPos(4, 5, 4);
    private static final int RADIUS = 2;

    private FusionPlantTests() {
    }

    private static BlockPos controllerPos(GameTestHelper helper) {
        return controllerPos(helper, RADIUS);
    }

    private static BlockPos controllerPos(GameTestHelper helper, int radius) {
        return controllerPos(helper, CORE, radius);
    }

    private static BlockPos controllerPos(GameTestHelper helper, BlockPos corePos, int radius) {
        return helper.absolutePos(corePos).offset(0, 1, -radius);
    }

    private static BlockPos injectorPos(GameTestHelper helper) {
        return injectorPos(helper, RADIUS);
    }

    private static BlockPos injectorPos(GameTestHelper helper, int radius) {
        return injectorPos(helper, CORE, radius);
    }

    private static BlockPos injectorPos(GameTestHelper helper, BlockPos corePos, int radius) {
        return helper.absolutePos(corePos).offset(-radius, 0, 0);
    }

    private static FusionControllerBlockEntity build(GameTestHelper helper, boolean cultivated) {
        return build(helper, cultivated, RADIUS);
    }

    private static FusionControllerBlockEntity build(GameTestHelper helper, boolean cultivated, int radius) {
        return build(helper, cultivated, CORE, radius);
    }

    private static FusionControllerBlockEntity build(GameTestHelper helper, boolean cultivated, BlockPos corePos, int radius) {
        ServerLevel level = helper.getLevel();
        BlockPos core = helper.absolutePos(corePos);
        for (int x = -radius; x <= radius; x++) {
            for (int y = -FusionStructure.FLOOR_DROP; y <= FusionStructure.CEILING_RISE; y++) {
                for (int z = -radius; z <= radius; z++) {
                    int faces = (Math.abs(x) == radius ? 1 : 0)
                            + (y == -FusionStructure.FLOOR_DROP || y == FusionStructure.CEILING_RISE ? 1 : 0)
                            + (Math.abs(z) == radius ? 1 : 0);
                    BlockState state = faces >= 2 ? NTBlocks.FUSION_CASING.get().defaultBlockState()
                            : faces == 1 ? NTBlocks.AQUAMARINE_STRUCTURAL_GLASS.get().defaultBlockState()
                            : Blocks.AIR.defaultBlockState();
                    level.setBlock(core.offset(x, y, z), state, Block.UPDATE_ALL);
                }
            }
        }
        PrismarineCrystalBlock.build(level, core, cultivated);
        level.setBlock(core.above(FusionStructure.CEILING_RISE), NTBlocks.FUSION_COLLECTOR.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(core.below(FusionStructure.FLOOR_DROP), NTBlocks.FUSION_COLLECTOR.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(injectorPos(helper, corePos, radius), NTBlocks.LASER_INJECTOR.get().defaultBlockState()
                .setValue(LaserInjectorBlock.FACING, Direction.EAST), Block.UPDATE_ALL);
        level.setBlock(controllerPos(helper, corePos, radius), NTBlocks.FUSION_CONTROLLER.get().defaultBlockState()
                .setValue(FusionControllerBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
        FusionControllerBlockEntity controller = (FusionControllerBlockEntity) level.getBlockEntity(controllerPos(helper, corePos, radius));
        controller.rescan(level);
        return controller;
    }

    private static void feedInjector(GameTestHelper helper, int power, float purity) {
        feedInjector(helper, power, purity, RADIUS);
    }

    private static void feedInjector(GameTestHelper helper, int power, float purity, int radius) {
        feedInjector(helper, power, purity, CORE, radius);
    }

    private static void feedInjector(GameTestHelper helper, int power, float purity, BlockPos corePos, int radius) {
        helper.onEachTick(() -> {
            if (helper.getLevel().getBlockEntity(injectorPos(helper, corePos, radius)) instanceof LaserInjectorBlockEntity injector) {
                BlockPos origin = injectorPos(helper, corePos, radius).west(3);
                injector.receivePower(power, Direction.EAST, origin);
                injector.receiveNewPurity(purity, Direction.EAST, origin);
            }
        });
    }

    public static void register(NTTestRegistrar r) {
        r.add("fusion/reloaded_controller_wakes_port_listeners", 20, helper -> {
            build(helper, true);
            ServerLevel level = helper.getLevel();
            BlockPos portPos = helper.absolutePos(CORE).offset(RADIUS, -1, 1);
            level.setBlock(portPos, NTBlocks.FUSION_PORT.get().defaultBlockState(), Block.UPDATE_ALL);
            BlockPos controllerAt = controllerPos(helper);
            ((FusionControllerBlockEntity) level.getBlockEntity(controllerAt)).rescan(level);

            BlockState controllerState = level.getBlockState(controllerAt);
            level.setBlock(controllerAt, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            level.setBlock(controllerAt, controllerState, Block.UPDATE_ALL);
            FusionControllerBlockEntity reloaded = (FusionControllerBlockEntity) level.getBlockEntity(controllerAt);
            FusionPortBlockEntity port = (FusionPortBlockEntity) level.getBlockEntity(portPos);
            helper.assertTrue(port.getController() == null, "an unscanned controller does not claim the port yet");

            int[] invalidations = {0};
            BlockCapabilityCache<EnergyHandler, Direction> cache = BlockCapabilityCache.create(Capabilities.Energy.BLOCK, level, portPos,
                    Direction.EAST, () -> true, () -> invalidations[0]++);
            helper.assertTrue(cache.getCapability() == null, "the port has no energy handler before the rescan");

            reloaded.rescan(level);
            helper.assertTrue(invalidations[0] > 0, "forming again notifies listeners on the port");
            helper.assertTrue(cache.getCapability() != null, "the port exposes an energy handler after the rescan");
            helper.succeed();
        });
    }
}
