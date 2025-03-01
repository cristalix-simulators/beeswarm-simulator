package dev.matswuuu.beeswarm.mod.data.stat;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.text.DecimalFormat;

@Value
public class Stat {

    String name;
    float value;
    boolean countable;

    public String getLocalizedName() {
        return String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, name);
    }

    public String getValue() {
        val decimalFormat = new DecimalFormat("#.##");
        val formatted = Double.parseDouble(decimalFormat.format(value));

        String color;
        if (value > 0) color = "§a+";
        else if (value < 0) color = "§c-";
        else color = "";

        return String.format(countable ? "%snum(%s)" : "%snum(%s)%%", color, formatted);
    }

}
