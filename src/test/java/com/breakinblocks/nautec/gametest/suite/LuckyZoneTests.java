package com.breakinblocks.nautec.gametest.suite;

import com.breakinblocks.nautec.events.LuckyFishingZoneEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class LuckyZoneTests {
    public static void register(NTTestRegistrar r) {
        r.add("fishing/spawn_skips_columns_in_unloaded_chunks", 20, 1, helper -> {
            ServerLevel level = helper.getLevel();
            BlockPos centre = helper.absolutePos(new BlockPos(4, 1, 4));
            if (!LuckyFishingZoneEvents.footprintLoaded(level, centre.getX(), centre.getZ(), 6)) {
                helper.fail("The loaded arena should count as a loaded footprint");
                return;
            }
            int farX = centre.getX() + 4_000_000;
            int farZ = centre.getZ() + 4_000_000;
            if (LuckyFishingZoneEvents.footprintLoaded(level, farX, farZ, 6)) {
                helper.fail("A column in ungenerated terrain should not count as loaded");
                return;
            }
            if (level.getChunkSource().getChunkNow(farX >> 4, farZ >> 4) != null) {
                helper.fail("Checking the footprint loaded the far chunk");
                return;
            }
            helper.succeed();
        });
    }

    private LuckyZoneTests() {
    }
}
