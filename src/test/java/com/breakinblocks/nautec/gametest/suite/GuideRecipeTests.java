package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.content.recipes.display.MachineRecipe;
import com.breakinblocks.nautec.content.recipes.display.MachineRecipeDisplay;
import com.breakinblocks.nautec.registries.NTRecipes;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

import java.util.HashSet;
import java.util.Set;

public final class GuideRecipeTests {
    private GuideRecipeTests() {
    }

    public static void register(NTTestRegistrar r) {
        r.add("guideme/all_machine_recipe_displays_roundtrip", 100, helper -> {
            Set<RecipeType<?>> types = new HashSet<>();
            var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            int checked = 0;
            try {
                for (RecipeHolder<?> holder : helper.getLevel().recipeAccess().recipeMap().values()) {
                    if (!(holder.value() instanceof MachineRecipe<?>)) continue;
                    types.add(holder.value().getType());
                    for (RecipeDisplay display : holder.value().display()) {
                        helper.assertTrue(display instanceof MachineRecipeDisplay, "machine recipe display for " + holder.id());
                        var serialized = RecipeDisplay.CODEC.encodeStart(ops, display).getOrThrow();
                        RecipeDisplay.CODEC.parse(ops, serialized).getOrThrow();
                        buffer.clear();
                        RecipeDisplay.STREAM_CODEC.encode(buffer, display);
                        RecipeDisplay decoded = RecipeDisplay.STREAM_CODEC.decode(buffer);
                        helper.assertTrue(serialized.equals(RecipeDisplay.CODEC.encodeStart(ops, decoded).getOrThrow()), "display network roundtrip for " + holder.id());
                        checked++;
                    }
                }
            } finally {
                buffer.release();
            }
            helper.assertValueEqual(NTRecipes.TYPES.getEntries().size(), types.size(), "all custom recipe types covered");
            helper.assertTrue(checked > 0, "machine recipe displays checked");
            helper.succeed();
        });
    }
}
