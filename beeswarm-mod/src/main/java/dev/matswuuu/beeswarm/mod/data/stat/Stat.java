package dev.matswuuu.beeswarm.mod.data.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import lombok.Builder;
import lombok.Value;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.i18n.I18n;

import java.text.DecimalFormat;

@Builder
@Value
public class Stat {

    String name;
    float value;
    float defaultValue;
    boolean countable;

    private String getColor(String positiveColor, String negativeColor) {
        String color;
        if (value > 0) color = positiveColor + "+";
        else if (value < 0) color = negativeColor;
        else color = "";
        return color;
    }

    /**
     * @param value Исходное значение
     * @return Значение с 2 знаками после запятой
     */
    private float getFormattedNumber(float value) {
        if (!countable) value *= 100;
        return (int) (value * 100) / 100F;
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, name.toLowerCase());
    }

    public String format(float value, String positiveColor,
                         String negativeColor, String format) {
        value = getFormattedNumber(value);
        val color = getColor(positiveColor, negativeColor);
        return String.format(countable ? "%s" + format : "%s" + format +    "%%", color, value);
    }

    public String format(float value, String positiveColor, String negativeColor) {
        return format(value, positiveColor, negativeColor, "num(%s)");
    }

    public String format(float value) {
        return format(value, "§a", "§c");
    }

    public String format() {
        return format(value - defaultValue);
    }

    public String getI18n() {
        val color = getColor("§a", "§c");
        val value = getFormattedNumber(this.value);
        // Используем двойные скобки, так как одинарные пропадают
        val stringValue = String.format(countable ? "%snum((%s))" : "%snum((%s))%%", color, value);
        return I18n.of(I18N.BEESWARM_KEY_VALUE, getLocalizedName(), stringValue);
    }

}
