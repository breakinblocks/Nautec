package com.breakinblocks.nautec.content.items.tools;



import net.minecraft.world.item.Item;
import java.util.List;
import com.breakinblocks.nautec.api.items.IPowerItem;
import com.breakinblocks.nautec.capabilities.NTCapabilities;
import com.breakinblocks.nautec.capabilities.power.IPowerStorage;
import com.breakinblocks.nautec.content.items.tiers.NTToolMaterials;
import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.NTDataComponentsUtils;
import com.breakinblocks.nautec.data.components.ComponentPowerStorage;
import com.breakinblocks.nautec.utils.ItemUtils;
import com.breakinblocks.nautec.utils.Tooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class AquarineShovelItem extends ShovelItem implements IPowerItem {
    private static final int POWER_PER_BLOCK = 2;

    public AquarineShovelItem(Properties properties) {
        super(NTToolMaterials.AQUARINE, properties.attributes(ShovelItem.createAttributes(NTToolMaterials.AQUARINE, 1.5f, -3.0f))
                .stacksTo(1)
                .component(NTDataComponents.IS_INFUSED,false)
                .component(NTDataComponents.ABILITY_ENABLED, false)
                .component(NTDataComponents.POWER, ComponentPowerStorage.withCapacity(1200))
        );
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        return 0;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        IPowerStorage powerStorage = stack.getCapability(NTCapabilities.PowerStorage.ITEM);
        if (powerStorage.getPowerStored() <= 0) {
            return InteractionResult.FAIL;
        }
        InteractionResult result = super.useOn(context);
        if (result.consumesAction() && !context.getLevel().isClientSide()) {
            powerStorage.tryDrainPower(1, false);
        }
        return result;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (miningEntity instanceof Player player) {
            IPowerStorage powerStorage = stack.getCapability(NTCapabilities.PowerStorage.ITEM);
            if (powerStorage != null) {
                powerStorage.tryDrainPower(1, false);
            }

            BlockHitResult hitResult = (BlockHitResult) player.pick(20.0D, 0.0F, false);
            Direction hitFace = hitResult.getDirection();

            if (NTDataComponentsUtils.isAbilityEnabled(stack)) {
                mine3x3(level, pos, stack, hitFace);
                return true;
            }
        }

        return super.mineBlock(stack, level, state, pos, miningEntity);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        IPowerStorage powerStorage = attacker.getItemInHand(InteractionHand.MAIN_HAND).getCapability(NTCapabilities.PowerStorage.ITEM);
        powerStorage.tryDrainPower(1, false);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isDamaged(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return ItemUtils.POWER_BAR_COLOR;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return ItemUtils.powerForDurabilityBar(stack);
    }

    @Override
    public int getMaxInput() {
        return ItemUtils.ITEM_POWER_INPUT;
    }

    @Override
    public int getMaxOutput() {
        return 100;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return NTDataComponentsUtils.isAbilityEnabled(stack) || stack.isEnchanted();
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        Tooltips.trans(tooltipComponents, "nautec.tool.shovel.ability", ChatFormatting.DARK_PURPLE);
        if(!NTDataComponentsUtils.isInfused(stack)){
            Tooltips.trans(tooltipComponents, "nautec.tool.infuse-me", ChatFormatting.DARK_GREEN);
        }else{
            Tooltips.transtrans(tooltipComponents, "nautec.tool.status", NTDataComponentsUtils.isAbilityEnabled(stack) ? "nautec.tool.enabled" : "nautec.tool.disabled", NTDataComponentsUtils.isAbilityEnabled(stack) ? ChatFormatting.GREEN : ChatFormatting.RED);
        }
        IPowerStorage powerStorage = stack.getCapability(NTCapabilities.PowerStorage.ITEM);
        Tooltips.transInsert(tooltipComponents, "nautec.tool.power", powerStorage.getPowerStored() + "/" + powerStorage.getPowerCapacity(), ChatFormatting.DARK_AQUA);
    }

    private void mine3x3(Level level, BlockPos pos, ItemStack stack, Direction hitFace) {
        IPowerStorage powerStorage = stack.getCapability(NTCapabilities.PowerStorage.ITEM);

        if (powerStorage != null && powerStorage.getPowerStored() > 0) {
            int blocksToBreak = powerStorage.getPowerStored() / POWER_PER_BLOCK;

            for (BlockPos targetPos : get3x3MiningArea(pos, hitFace)) {
                if (blocksToBreak > 0 && canMine(level, targetPos, level.getBlockState(targetPos))) {
                    blocksToBreak = breakBlock(level, targetPos, powerStorage, blocksToBreak);
                }
            }
        }
    }

    private Iterable<BlockPos> get3x3MiningArea(BlockPos center, Direction hitFace) {
        return switch (hitFace) {
            case UP, DOWN ->
                    BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1));
            case NORTH, SOUTH ->
                    BlockPos.betweenClosed(center.offset(-1, -1, 0), center.offset(1, 1, 0));
            case EAST, WEST ->
                    BlockPos.betweenClosed(center.offset(0, -1, -1), center.offset(0, 1, 1));
            default ->
                    BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1));
        };
    }



    private boolean canMine(Level level, BlockPos pos, BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_SHOVEL) && level.getBlockEntity(pos) == null;
    }

    private int breakBlock(Level level, BlockPos pos, IPowerStorage powerStorage, int blocksToBreak) {
        BlockState state = level.getBlockState(pos);

        if (!canMine(level,pos,state) || blocksToBreak <= 0 || powerStorage.getPowerStored() < POWER_PER_BLOCK) {
            return blocksToBreak;
        }

        level.destroyBlock(pos, true);
        powerStorage.tryDrainPower(POWER_PER_BLOCK, false);
        return --blocksToBreak;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}
