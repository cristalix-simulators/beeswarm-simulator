package dev.matswuuu.beeswarm.util;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.Stat;
import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;

@UtilityClass
public class StatFormatter {

    public static final String POSITIVE_COLOR = "§a";
    public static final String NEGATIVE_COLOR = "§c";

    public String getLocalizedName(String statName) {
        return String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, statName.toLowerCase());
    }

    public String getLocalizedName(Stat stat) {
        return getLocalizedName(stat.getName());
    }

    private String getColor(float value, String positiveColor, String negativeColor) {
        String color;
        if (value > 0) color = positiveColor + "+";
        else if (value < 0) color = negativeColor;
        else color = "";
        return color;
    }

    private float getFormattedNumber(Stat stat, float value) {
        if (!stat.isCountable()) value *= 100;
        return (int) (value * 100) / 100F;
    }

    public String format(Stat stat, float value,
                         String positiveColor, String negativeColor,
                         String format) {
        value = getFormattedNumber(stat, value);
        val color = getColor(value, positiveColor, negativeColor);
        return String.format(stat.isCountable() ? "%s" + format : "%s" + format + "%%", color, value);
    }

    public String format(Stat stat,
                         String positiveColor, String negativeColor,
                         String format) {
        var value = stat.getValue();
        value = getFormattedNumber(stat, stat.getValue());
        val color = getColor(value, positiveColor, negativeColor);
        return String.format(stat.isCountable() ? "%s" + format : "%s" + format + "%%", color, value);
    }

    public String format(Stat stat,
                         String positiveColor, String negativeColor) {
        return format(stat, positiveColor, negativeColor, "num(%s)");
    }

    public String format(Stat stat) {
        return format(stat, POSITIVE_COLOR, NEGATIVE_COLOR);
    }

}
