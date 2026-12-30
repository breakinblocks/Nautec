package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.blockentities.EnergyConverterBlockEntity;
import com.breakinblocks.nautec.content.resonance.PrismaticEmitterBlockEntity;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class PrismaticEmitterTests {
    private static final BlockPos EMITTER = new BlockPos(4, 1, 4);

    private PrismaticEmitterTests() {
    }

    private static PrismaticEmitterBlockEntity emitter(GameTestHelper helper) {
        return emitter(helper, EMITTER);
    }

    private static PrismaticEmitterBlockEntity emitter(GameTestHelper helper, BlockPos relative) {
        helper.getLevel().setBlock(helper.absolutePos(relative), NTBlocks.PRISMATIC_EMITTER.get().defaultBlockState(), Block.UPDATE_ALL);
        return (PrismaticEmitterBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(relative));
    }

    private static BlockPos converter(GameTestHelper helper, BlockPos relative) {
        BlockPos pos = helper.absolutePos(relative);
        helper.getLevel().setBlock(pos, NTBlocks.ENERGY_CONVERTER.get().defaultBlockState(), Block.UPDATE_ALL);
        return pos;
    }

    private static int stored(GameTestHelper helper, BlockPos pos) {
        return ((EnergyConverterBlockEntity) helper.getLevel().getBlockEntity(pos)).getFeBuffer().getAmountAsInt();
    }

    public static void register(NTTestRegistrar r) {
        r.add("emitter/feeds_every_linked_machine", 60, helper -> {
            PrismaticEmitterBlockEntity emitter = emitter(helper);
            BlockPos first = converter(helper, new BlockPos(1, 1, 1));
            BlockPos second = converter(helper, new BlockPos(7, 1, 7));
            helper.assertValueEqual(emitter.toggle(first, Direction.UP), PrismaticEmitterBlockEntity.LinkResult.LINKED, "first link");
            helper.assertValueEqual(emitter.toggle(second, Direction.UP), PrismaticEmitterBlockEntity.LinkResult.LINKED, "second link");
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertValueEqual(emitter.getPort().insert(20_000, tx), 20_000, "the emitter takes FE from cables");
                tx.commit();
            }
            try (Transaction tx = Transaction.openRoot()) {
                helper.assertValueEqual(emitter.getPort().extract(100, tx), 0, "nothing can pull FE back out of an emitter");
            }
            helper.succeedWhen(() -> {
                helper.assertValueEqual(emitter.getEnergyStorage().getAmountAsInt(), 0, "the emitter sent everything");
                helper.assertValueEqual(stored(helper, first) + stored(helper, second), 20_000, "nothing is lost on a local link");
                helper.assertTrue(stored(helper, first) > 0 && stored(helper, second) > 0, "both machines were fed");
            });
        });
    }
}
