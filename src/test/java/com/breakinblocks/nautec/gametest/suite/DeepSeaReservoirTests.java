package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.reservoir.DeepSeaReservoirBlockEntity;
import com.breakinblocks.nautec.content.reservoir.DeepSeaReservoirItem;
import com.breakinblocks.nautec.content.reservoir.ReservoirFluid;
import com.breakinblocks.nautec.content.reservoir.ReservoirStructure;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.List;

public final class DeepSeaReservoirTests {
    private static final BlockPos BASE = new BlockPos(4, 1, 4);
    private static final BlockPos CORE = BASE.above();
    private static FluidResource water() {
        return FluidResource.of(Fluids.WATER);
    }

    private DeepSeaReservoirTests() {
    }

    private static InteractionResult place(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos clicked = helper.absolutePos(BASE);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(clicked), Direction.UP, clicked, false);
        BlockPlaceContext context = new BlockPlaceContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, stack, hit);
        return ((DeepSeaReservoirItem) stack.getItem()).place(context);
    }

    private static DeepSeaReservoirBlockEntity placed(GameTestHelper helper, ItemStack stack) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        InteractionResult result = place(helper, player, stack);
        helper.assertTrue(result.consumesAction(), "placing the reservoir works, got " + result);
        return helper.getBlockEntity(CORE, DeepSeaReservoirBlockEntity.class);
    }

    private static int insert(ResourceHandler<FluidResource> handler, int amount) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler.insert(water(), amount, transaction);
            transaction.commit();
            return inserted;
        }
    }

    private static int extract(ResourceHandler<FluidResource> handler, int amount) {
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = handler.extract(water(), amount, transaction);
            transaction.commit();
            return extracted;
        }
    }

    public static void register(NTTestRegistrar r) {
        r.add("reservoir/needs_a_clear_space", 20, helper -> {
            helper.setBlock(BASE.offset(1, 2, -1), Blocks.STONE);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            ItemStack stack = new ItemStack(NTBlocks.DEEP_SEA_RESERVOIR.get());
            InteractionResult result = place(helper, player, stack);
            helper.assertFalse(result.consumesAction(), "a blocked space refuses the reservoir");
            helper.assertBlockNotPresent(NTBlocks.DEEP_SEA_RESERVOIR.get(), CORE);
            helper.assertBlockNotPresent(NTBlocks.DEEP_SEA_RESERVOIR_PART.get(), BASE);
            helper.assertValueEqual(1, stack.getCount(), "the item is kept");
            helper.succeed();
        });

        r.add("reservoir/holds_past_the_int_limit", 20, helper -> {
            DeepSeaReservoirBlockEntity reservoir = placed(helper, new ItemStack(NTBlocks.DEEP_SEA_RESERVOIR.get()));
            ResourceHandler<FluidResource> tank = reservoir.tank();
            helper.assertValueEqual(500_000_000_000L, DeepSeaReservoirBlockEntity.capacityFor(1), "tier 1 holds 500M buckets");
            helper.assertValueEqual(2_000_000_000_000L, DeepSeaReservoirBlockEntity.capacityFor(2), "tier 2 holds 2000M buckets");
            helper.assertValueEqual(10_000_000_000_000L, DeepSeaReservoirBlockEntity.capacityFor(3), "tier 3 holds 10000M buckets");
            helper.assertValueEqual(50_000_000_000_000L, DeepSeaReservoirBlockEntity.capacityFor(4), "tier 4 holds 50000M buckets");
            for (int i = 0; i < 3; i++) {
                helper.assertValueEqual(Integer.MAX_VALUE, insert(tank, Integer.MAX_VALUE), "a full int of water fits");
            }
            long expected = 3L * Integer.MAX_VALUE;
            helper.assertValueEqual(expected, reservoir.amount(), "the amount passes the int limit");
            helper.assertValueEqual(expected, tank.getAmountAsLong(0), "the handler reports the long amount");
            helper.assertValueEqual(Integer.MAX_VALUE, tank.getAmountAsInt(0), "the int view clamps");
            helper.assertValueEqual(Integer.MAX_VALUE, extract(tank, Integer.MAX_VALUE), "a full int comes back out");
            helper.assertValueEqual(expected - Integer.MAX_VALUE, reservoir.amount(), "the rest stays");
            helper.succeed();
        });

        r.add("reservoir/breaks_into_one_item_that_keeps_everything", 40, helper -> {
            DeepSeaReservoirBlockEntity reservoir = placed(helper, new ItemStack(NTBlocks.DEEP_SEA_RESERVOIR.get()));
            reservoir.upgradeTo(3);
            insert(reservoir.tank(), 64_000);
            ServerLevel level = helper.getLevel();
            BlockPos core = helper.absolutePos(CORE);
            level.removeBlock(helper.absolutePos(BASE.offset(1, 0, 1)), false);
            for (int cell = 0; cell < ReservoirStructure.CELLS; cell++) {
                BlockPos pos = ReservoirStructure.cellPos(core, cell);
                helper.assertTrue(level.getBlockState(pos).isAir(), "cell " + cell + " is cleared");
            }
            AABB area = new AABB(core).inflate(3);
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, area);
            helper.assertValueEqual(1, drops.size(), "exactly one item drops");
            ItemStack dropped = drops.getFirst().getItem();
            helper.assertTrue(dropped.is(NTBlocks.DEEP_SEA_RESERVOIR.asItem()), "the drop is the reservoir");
            helper.assertValueEqual(3, dropped.get(NTDataComponents.RESERVOIR_TIER.get()), "the drop keeps its tier");
            ReservoirFluid fluid = dropped.get(NTDataComponents.RESERVOIR_FLUID.get());
            helper.assertTrue(fluid != null && fluid.amount() == 64_000L && fluid.resource().equals(water()), "the drop keeps its water, got " + fluid);
            drops.getFirst().discard();

            DeepSeaReservoirBlockEntity again = placed(helper, dropped.copy());
            helper.assertValueEqual(3, again.tier(), "placing it again restores the tier");
            helper.assertValueEqual(64_000L, again.amount(), "placing it again restores the water");
            helper.succeed();
        });
    }
}
