package dev.matswuuu.beeswarm.data.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.Describable;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.beeswarm.util.StatFormatter;
import dev.matswuuu.beeswarm.util.TypableObject;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class Stat implements TypableObject, Describable {

    public static final Map<String, Class<?>> TYPE_MAP = new HashMap<>();

    static {
        TYPE_MAP.put("countable", CountableStat.class);
        TYPE_MAP.put("percentage", PercentageStat.class);
        TYPE_MAP.put("progressive", ProgressiveStat.class);
    }

    String name;
    float value;
    float multiplier = 1;
    transient float minValue = -Float.MAX_VALUE;
    transient float maxValue = Float.MAX_VALUE;

    public Stat() {

    }

    public Stat(String name, float value) {
        this.name = name;
        this.value = value;
    }

    public Stat(String name, float value, float multiplier) {
        this.name = name;
        this.value = value;
        this.multiplier = multiplier;
    }

    public static String getType(Class<?> statClass) {
        return TYPE_MAP.entrySet().stream()
                .filter(e -> e.getValue().equals(statClass))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("No stat for %s", statClass)))
                .getKey();
    }

    abstract public Stat copy();

    abstract public String getPrefix();

    abstract public String getSuffix();

    abstract public float getFormattedNumber(float value);

    abstract public String getI18n(String color);

    protected void copyLimitsTo(Stat stat) {
        stat.setMinValue(minValue);
        stat.setMaxValue(maxValue);
    }

    @Override
    public Class<?> getObjectClass(String objectType) {
        return TYPE_MAP.get(objectType);
    }

    @Override
    public String getObjectType(Class<?> objectClass) {
        return getType(objectClass);
    }

    @Override
    public String getClassifier() {
        return "stat";
    }

    @Override
    public String getLocalizedName() {
        return String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, name.toLowerCase());
    }

    @Override
    public List<List<String>> getCharacteristics() {
        val v = I18n.of(I18N.BEESWARM_STAT_VALUE, getFormattedNumber(multipliedValue()));
        return Collections.singletonList(Collections.singletonList(v));
    }

    public Stat setMultiplier(float multiplier) {
        this.multiplier = Math.max(1, multiplier);
        return this;
    }

    public float multipliedValue() {
        return limit(value * multiplier);
    }

    public float limit(float value) {
        return Math.max(minValue, Math.min(maxValue, value));
    }

    public void sum(float value) {
        this.value += value;
    }

    public void addMultiplier(float multiplier) {
        this.multiplier *= multiplier;
    }

    public void removeMultiplier(float multiplier) {
        this.multiplier /= multiplier;
    }

    protected String getColor(String positiveColor, String negativeColor) {
        return StatFormatter.getColor(this, positiveColor, negativeColor);
    }

    public String formatValue(String positiveColor, String negativeColor, String format) {
        float formattedValue;
        if (value == 0D && multiplier != 1D) {
            formattedValue = multiplier;
        } else {
            formattedValue = getFormattedNumber(multipliedValue());
        }

        val color = StatFormatter.getColor(this, positiveColor, negativeColor);
        return String.format(color + getPrefix() + format + getSuffix(), formattedValue);
    }

    public String formatValue(String positiveColor, String negativeColor) {
        return formatValue(positiveColor, negativeColor, "%s");
    }

    public String formatValue() {
        return formatValue("§a", "§c");
    }

    public String getI18n() {
        val color = getColor("§a", "§c");
        return getI18n(color);
    }

}
