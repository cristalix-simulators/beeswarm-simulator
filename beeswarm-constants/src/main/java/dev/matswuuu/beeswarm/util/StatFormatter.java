package dev.matswuuu.beeswarm.util;

import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class StatFormatter {

    public String getColor(Stat stat, String positiveColor, String negativeColor) {
        String color;
        if (stat.getValue() > 0) {
            color = positiveColor + "+";
        } else if (stat.getValue() < 0) {
            color = negativeColor;
        } else if (stat.getMultiplier() > 1) {
            color = positiveColor;
        } else if (stat.getMultiplier() < 1) {
            color = negativeColor;
        } else {
            color = "";
        }
        return color;
    }

    public String formatValue(Stat stat,
                              float value,
                              String positiveColor, String negativeColor,
                              String format) {
        value = stat.limit(value);
        value = stat.getFormattedNumber(value);
        val color = getColor(stat, positiveColor, negativeColor);
        return String.format("%s" + format + stat.getSuffix(), color, value);
    }

}
