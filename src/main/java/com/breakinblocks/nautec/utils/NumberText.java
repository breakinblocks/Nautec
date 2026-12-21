package com.breakinblocks.nautec.utils;

import java.util.Locale;

public final class NumberText {
    private static final long[] STEPS = {
            1_000_000_000_000_000_000L, 1_000_000_000_000_000L, 1_000_000_000_000L, 1_000_000_000L, 1_000_000L, 1_000L
    };
    private static final String[] SUFFIXES = {"Qi", "Qa", "T", "B", "M", "k"};

    private NumberText() {
    }

    public static String compact(long value) {
        if (value < 0) {
            return value == Long.MIN_VALUE ? "-9.2Qi" : "-" + compact(-value);
        }
        for (int i = 0; i < STEPS.length; i++) {
            if (value >= STEPS[i]) {
                return trimmed(value / (double) STEPS[i], SUFFIXES[i]);
            }
        }
        return Long.toString(value);
    }

    public static String full(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    private static String trimmed(double value, String suffix) {
        String text = String.format(Locale.ROOT, value >= 100 ? "%.0f" : "%.1f", value);
        return (text.endsWith(".0") ? text.substring(0, text.length() - 2) : text) + suffix;
    }
}
