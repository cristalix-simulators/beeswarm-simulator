package dev.matswuuu.beeswarm.mod.data.stat;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.Value;
import lombok.val;

import java.text.DecimalFormat;

@Value
public class Stat {

    String name;
    float value;
    float defaultValue;
    boolean countable;

    public String getLocalizedName() {
        return String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, name);
    }

    public String format(float value, String positiveColor, String negativeColor) {
        if (!countable) value *= 100;
        val decimalFormat = new DecimalFormat("#.##");
        val formatted = Double.parseDouble(decimalFormat.format(value));

        String color;
        if (value > 0) color = positiveColor + "+";
        else if (value < 0) color = negativeColor;
        else color = "";

        return String.format(countable ? "%snum(%s)" : "%snum(%s)%%", color, formatted);
    }

    public String format() {
        return format(value - defaultValue, "§a", "§c");
    }

}
