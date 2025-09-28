package dev.matswuuu.beeswarm.util;

import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class StatFormatter {

    public String getColor(float value, String positiveColor, String negativeColor) {
        String color;
        if (value > 0) color = positiveColor + "+";
        else if (value < 0) color = negativeColor;
        else color = "";
        return color;
    }

    public String formatValue(Stat stat,
                              float value,
                              String positiveColor, String negativeColor,
                              String format) {
        value = stat.getFormattedNumber(value);
        val color = getColor(value, positiveColor, negativeColor);
        return String.format("%s" + format + stat.getSuffix(), color, value);
    }

}
