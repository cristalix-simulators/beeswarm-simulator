package dev.matswuuu.beeswarm.stat.data;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.apache.commons.lang3.SerializationUtils;

import java.io.Serializable;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class Stat implements Cloneable, Serializable {

    String name;
    float defaultValue;
    int index;

    @NonFinal
    float value;

    protected Stat(String name, float defaultValue, int index) {
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
        this.index = index;
    }

    abstract protected String getSuffix();

    abstract protected float getFormattedNumber(float value);

    abstract public String getI18NStateKey(boolean active);

    private String getColor(String positiveColor, String negativeColor) {
        String color;
        if (value > 0) color = positiveColor + "+";
        else if (value < 0) color = negativeColor;
        else color = "";
        return color;
    }

    public void sum(float value) {
        this.value += value;
    }

    public float getDisplayValue() {
        return value - defaultValue;
    }

    public String getLocalizedName() {
        return I18NPattern.STAT_LOCALIZED_NAME_PATTERN.formatted(name.toLowerCase());
    }

    public String i18nOf(boolean active, Object... args) {
        return I18n.of(getI18NStateKey(active), args);
    }

    public String formatValue(float value, String positiveColor, String negativeColor, String format) {
        value = getFormattedNumber(value);
        var color = getColor(positiveColor, negativeColor);
        return String.format("%s" + format + getSuffix(), color, value);
    }

    public String formatValue(float value, String positiveColor, String negativeColor) {
        return formatValue(value, positiveColor, negativeColor, "%s");
    }

    public String formatValue(float value) {
        return formatValue(value, "§a", "§c");
    }

    public String formatValue() {
        return formatValue(value - defaultValue);
    }

    public String getLocalizedStat() {
        var color = getColor("§a", "§c");
        var value = getFormattedNumber(this.value);
        var stringValue = String.format("%s%s" + getSuffix(), color, value);
        return I18n.of(I18N.BEESWARM_KEY_VALUE, getLocalizedName(), stringValue);
    }

    @SneakyThrows
    @Override
    public Stat clone() {
        return SerializationUtils.clone(this);
    }

}
