package com.breakinblocks.nautec.compat.jei;

import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.data.components.ComponentPowerStorage;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class PowerSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
    public static final PowerSubtypeInterpreter INSTANCE = new PowerSubtypeInterpreter();

    private PowerSubtypeInterpreter() {
    }

    @Override
    public @Nullable Object getSubtypeData(ItemStack stack, UidContext context) {
        if (context != UidContext.Ingredient) {
            return null;
        }
        ComponentPowerStorage storage = stack.get(NTDataComponents.POWER);
        return storage != null && storage.powerStored() > 0 ? "charged" : null;
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
        Object data = getSubtypeData(stack, context);
        return data == null ? "" : data.toString();
    }
}
