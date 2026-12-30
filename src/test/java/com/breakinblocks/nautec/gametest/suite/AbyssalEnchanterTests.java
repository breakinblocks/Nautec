package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.enchanter.AbyssalEnchanterBlockEntity;
import com.breakinblocks.nautec.content.enchanter.AbyssalEnchanterItem;
import com.breakinblocks.nautec.content.enchanter.EnchanterStructure;
import com.breakinblocks.nautec.content.enchanter.EnchantingOutcome;
import com.breakinblocks.nautec.registries.NTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class AbyssalEnchanterTests {
    private static final BlockPos CORE = new BlockPos(4, 1, 4);

    private AbyssalEnchanterTests() {
    }

    private static InteractionResult place(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos clicked = helper.absolutePos(CORE);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(clicked), Direction.UP, clicked, false);
        return ((AbyssalEnchanterItem) stack.getItem()).place(new BlockPlaceContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, stack, hit));
    }

    private static AbyssalEnchanterBlockEntity placed(GameTestHelper helper) {
        InteractionResult result = place(helper, helper.makeMockPlayer(GameType.SURVIVAL), new ItemStack(NTBlocks.ABYSSAL_ENCHANTER.get()));
        helper.assertTrue(result.consumesAction(), "placing the enchanter works, got " + result);
        return helper.getBlockEntity(CORE, AbyssalEnchanterBlockEntity.class);
    }

    private static Holder<Enchantment> enchantment(GameTestHelper helper, ResourceKey<Enchantment> key) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    public static void register(NTTestRegistrar r) {
        r.add("enchanter/needs_a_clear_space", 20, helper -> {
            helper.setBlock(CORE.offset(1, 1, 1), Blocks.STONE);
            ItemStack stack = new ItemStack(NTBlocks.ABYSSAL_ENCHANTER.get());
            InteractionResult result = place(helper, helper.makeMockPlayer(GameType.SURVIVAL), stack);
            helper.assertFalse(result.consumesAction(), "a blocked space refuses the enchanter");
            helper.assertBlockNotPresent(NTBlocks.ABYSSAL_ENCHANTER.get(), CORE);
            helper.assertValueEqual(1, stack.getCount(), "the item is kept");
            helper.succeed();
        });

        r.add("enchanter/breaking_a_part_drops_one_item", 20, helper -> {
            AbyssalEnchanterBlockEntity enchanter = placed(helper);
            enchanter.getItemStackHandler().setStackInSlot(AbyssalEnchanterBlockEntity.REAGENT_SLOT, new ItemStack(Items.QUARTZ, 7));
            helper.getLevel().destroyBlock(helper.absolutePos(CORE.offset(1, 1, -1)), true);
            BlockPos core = helper.absolutePos(CORE);
            for (int cell = 0; cell < EnchanterStructure.CELLS; cell++) {
                helper.assertTrue(helper.getLevel().getBlockState(EnchanterStructure.cellPos(core, cell)).isAir(), "cell " + cell + " is cleared");
            }
            List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(core).inflate(3));
            int machines = 0;
            int quartz = 0;
            for (ItemEntity drop : drops) {
                if (drop.getItem().is(NTBlocks.ABYSSAL_ENCHANTER.asItem())) {
                    machines += drop.getItem().getCount();
                }
                if (drop.getItem().is(Items.QUARTZ)) {
                    quartz += drop.getItem().getCount();
                }
            }
            helper.assertValueEqual(1, machines, "one enchanter drops");
            helper.assertValueEqual(7, quartz, "its inventory drops too");
            helper.succeed();
        });

        r.add("enchanter/low_purity_varies_and_curses", 20, helper -> {
            Holder<Enchantment> sharpness = enchantment(helper, Enchantments.SHARPNESS);
            int changed = 0;
            int cursed = 0;
            for (int i = 0; i < 400; i++) {
                EnchantingOutcome outcome = EnchantingOutcome.roll(helper.getLevel().registryAccess(), new ItemStack(Items.DIAMOND_SWORD), sharpness, 3, 0F,
                        helper.getLevel().getRandom());
                helper.assertTrue(outcome.result().is(Items.DIAMOND_SWORD), "the item is never destroyed");
                helper.assertFalse(EnchantmentHelper.getEnchantmentsForCrafting(outcome.result()).isEmpty(), "something is always enchanted");
                if (outcome.kind() != EnchantingOutcome.Kind.EXACT) {
                    changed++;
                }
                if (outcome.curse() != null) {
                    cursed++;
                }
            }
            helper.assertTrue(changed > 200, "purity 0 changes most results, got " + changed);
            helper.assertTrue(cursed > 10, "purity 0 sometimes curses, got " + cursed);
            for (int i = 0; i < 200; i++) {
                EnchantingOutcome outcome = EnchantingOutcome.roll(helper.getLevel().registryAccess(), new ItemStack(Items.DIAMOND_SWORD), sharpness, 3, 0.6F,
                        helper.getLevel().getRandom());
                helper.assertTrue(outcome.curse() == null, "no curses at purity 0.5 or higher");
            }
            helper.succeed();
        });
    }
}
