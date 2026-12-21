package com.breakinblocks.nautec.content.reservoir;

import com.breakinblocks.nautec.utils.NumberText;

public final class ReservoirText {
    private static final String[] NUMERALS = {"I", "II", "III", "IV"};

    private ReservoirText() {
    }

    public static String numeral(int tier) {
        return NUMERALS[Math.clamp(tier, 1, NUMERALS.length) - 1];
    }

    public static String buckets(long millibuckets) {
        return compact(millibuckets / 1000L);
    }

    public static String compact(long value) {
        return NumberText.compact(value);
    }

    public static String full(long value) {
        return NumberText.full(value);
    }
}
