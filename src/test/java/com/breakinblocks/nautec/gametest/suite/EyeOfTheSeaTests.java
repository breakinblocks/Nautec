package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.data.NTDataComponents;
import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.content.entities.EyeOfTheSeaEntity;
import com.breakinblocks.nautec.content.items.EyeOfTheSeaItem;
import com.breakinblocks.nautec.content.items.SeaEyeSearch;
import com.breakinblocks.nautec.content.items.SeaEyeTarget;
import com.breakinblocks.nautec.registries.NTItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class EyeOfTheSeaTests {
    public static void register(NTTestRegistrar r) {
        r.add("eye_of_the_sea/nothing_found_keeps_the_eye", 600, helper -> {
            ServerLevel level = helper.getLevel();
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            ItemStack stack = new ItemStack(NTItems.EYE_OF_THE_SEA.get());
            stack.set(NTDataComponents.SEA_EYE_TARGET.get(), SeaEyeTarget.GATEWAYS);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            int radius = NTConfig.eyeOfTheSeaSearchRadius;
            InteractionResult result;
            try {
                NTConfig.eyeOfTheSeaSearchRadius = 2;
                if (EyeOfTheSeaItem.locate(level, player.blockPosition(), SeaEyeTarget.GATEWAYS) != null) {
                    helper.succeed();
                    return;
                }
                result = stack.getItem().use(level, player, InteractionHand.MAIN_HAND).getResult();
            } finally {
                NTConfig.eyeOfTheSeaSearchRadius = radius;
            }
            if (!result.consumesAction()) {
                helper.fail("Using the eye should start a search, got " + result);
                return;
            }
            try {
                Field executor = SeaEyeSearch.class.getDeclaredField("EXECUTOR");
                executor.setAccessible(true);
                ((ExecutorService) executor.get(null)).submit(() -> {
                }).get(30, TimeUnit.SECONDS);
            } catch (ReflectiveOperationException | InterruptedException | ExecutionException | TimeoutException e) {
                helper.fail("Could not wait for the background search: " + e);
                return;
            }
            helper.succeedWhen(() -> {
                helper.assertTrue(!SeaEyeSearch.isSearching(player.getUUID()), "the background search finishes");
                helper.assertValueEqual(1, player.getMainHandItem().getCount(), "a failed throw keeps the eye");
                AABB around = new AABB(player.blockPosition()).inflate(8);
                helper.assertTrue(level.getEntitiesOfClass(EyeOfTheSeaEntity.class, around).isEmpty(), "a failed throw spawns no eye");
            });
        });
    }

}
