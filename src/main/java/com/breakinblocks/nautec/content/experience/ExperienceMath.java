package com.breakinblocks.nautec.content.experience;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class ExperienceMath {
    public static final long MAX_POINTS = Integer.MAX_VALUE;
    public static final long MAX_LEVEL = 1_000_000_000L;

    public static final int RETRIEVE = 0;
    public static final int STORE = 1;
    public static final int RETRIEVE_ALL = 2;
    public static final int STORE_ALL = 3;
    public static final int SET_LEVEL = 4;

    private static final long LEVEL_17 = 394;
    private static final long LEVEL_32 = 1628;

    private ExperienceMath() {
    }

    public static long pointsAtLevel(long level) {
        long l = Math.clamp(level, 0, MAX_LEVEL);
        if (l <= 16) {
            return l * l + 6 * l;
        }
        if (l <= 31) {
            return (5 * l * l - 81 * l + 720) / 2;
        }
        return (9 * l * l - 325 * l + 4440) / 2;
    }

    public static int pointsToNext(long level) {
        if (level >= 30) {
            return (int) Math.min(Integer.MAX_VALUE, 112 + (level - 30) * 9);
        }
        return (int) (level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2);
    }

    public static long levelFor(long points) {
        long p = Math.max(0, points);
        long level;
        if (p < LEVEL_17) {
            level = (long) (Math.sqrt(p + 9.0) - 3.0);
        } else if (p < LEVEL_32) {
            level = (long) ((81.0 + Math.sqrt(6561.0 - 20.0 * (720.0 - 2.0 * p))) / 10.0);
        } else {
            level = (long) ((325.0 + Math.sqrt(105625.0 - 36.0 * (4440.0 - 2.0 * p))) / 18.0);
        }
        level = Math.clamp(level, 0, MAX_LEVEL);
        while (level > 0 && pointsAtLevel(level) > p) {
            level--;
        }
        while (level < MAX_LEVEL && pointsAtLevel(level + 1) <= p) {
            level++;
        }
        return level;
    }

    public static long pointsOf(int level, float progress) {
        int span = pointsToNext(level);
        long partial = Math.clamp(Math.round((double) progress * span), 0, span - 1);
        return pointsAtLevel(level) + partial;
    }

    public static long pointsOf(Player player) {
        return pointsOf(player.experienceLevel, player.experienceProgress);
    }

    public static long shifted(int level, float progress, long levels) {
        long target = level + levels;
        if (target < 0) {
            return 0;
        }
        int span = pointsToNext(target);
        long partial = Math.clamp(Math.round((double) progress * span), 0, span - 1);
        return pointsAtLevel(target) + partial;
    }

    public static long target(int action, int value, int level, float progress) {
        return switch (action) {
            case RETRIEVE -> shifted(level, progress, Math.max(0, value));
            case STORE -> shifted(level, progress, -(long) Math.max(0, value));
            case RETRIEVE_ALL -> Long.MAX_VALUE;
            case STORE_ALL -> 0;
            case SET_LEVEL -> pointsAtLevel(Math.max(0, value));
            default -> pointsOf(level, progress);
        };
    }

    public static long settle(long current, long target, long storedPoints, long roomPoints) {
        if (target > current) {
            long capped = Math.min(target, Math.max(current, MAX_POINTS));
            return current + Math.min(capped - current, Math.max(0, storedPoints));
        }
        return current - Math.min(current - target, Math.max(0, roomPoints));
    }

    public static void set(Player player, long points) {
        long clamped = Math.max(0, points);
        int level = (int) levelFor(clamped);
        int partial = (int) (clamped - pointsAtLevel(level));
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.setExperienceLevels(level);
            serverPlayer.setExperiencePoints(partial);
        } else {
            player.experienceLevel = level;
            player.experienceProgress = partial / (float) pointsToNext(level);
        }
        player.totalExperience = (int) Math.min(MAX_POINTS, clamped);
    }
}
