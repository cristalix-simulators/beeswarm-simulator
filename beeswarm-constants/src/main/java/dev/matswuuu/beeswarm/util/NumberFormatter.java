package dev.matswuuu.beeswarm.util;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;

import java.text.DecimalFormat;
import java.util.*;

@UtilityClass
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NumberFormatter {

    private final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");
    private final DecimalFormat SIMPLE_DECIMAL_FORMAT = new DecimalFormat("#,###");
    private final NavigableMap<Long, String> suffixes = new TreeMap<Long, String>(){{
        put(1_000L, "K");
        put(1_000_000L, "M");
        put(1_000_000_000L, "B");
        put(1_000_000_000_000L, "T");
        put(1_000_000_000_000_000L, "Q");
    }};

    public String formatNumber(double v) {
        if (v < 0) return DECIMAL_FORMAT.format(v);
        val value = (long) v;
        if (v < 1_000) return String.valueOf(value);

        val entry = suffixes.floorEntry(value);
        val divideBy = entry.getKey();
        val suffix = entry.getValue();

        val truncated = value / (divideBy / 10);
        val hasDecimal = truncated < 100 && (truncated / 10d) != (truncated / 10);
        return hasDecimal ? (truncated / 10d) + suffix : (truncated / 10) + suffix;
    }

    public String simple(double v) {
        return SIMPLE_DECIMAL_FORMAT.format(v);
    }

}
