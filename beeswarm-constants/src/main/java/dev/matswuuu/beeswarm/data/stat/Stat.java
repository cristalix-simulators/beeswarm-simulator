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
@NoArgsConstructor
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
    List<Float> multipliers = new ArrayList<>();

    public Stat(String name, float value) {
        this.name = name;
        this.value = value;
    }

    public static String getType(Class<?> statClass) {
        return TYPE_MAP.entrySet().stream()
                .filter(e -> e.getValue().equals(statClass))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("No stat for %s", statClass)))
                .getKey();
    }

    abstract public Stat copy();

    abstract public String getSuffix();

    abstract public float getFormattedNumber(float value);

    abstract public String getI18NStateKey(boolean active);

    abstract public String getI18n(String color);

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
        val v = I18n.of(I18N.BEESWARM_STAT_VALUE, getFormattedNumber(value));
        return Collections.singletonList(Collections.singletonList(v));
    }

    public float getValue() {
        if (multipliers.isEmpty()) return value;

        var v = value;
        for (val multiplier : multipliers) {
            v += v * multiplier;
        }
        return v;
    }

    public void sum(float value) {
        this.value += value;
    }

    public void addMultiplier(float multiplier) {
        this.multipliers.add(multiplier);
    }

    public void removeMultiplier(float multiplier) {
        this.multipliers.remove(multiplier);
    }

    protected String getColor(String positiveColor, String negativeColor) {
        return StatFormatter.getColor(value, positiveColor, negativeColor);
    }

    public String i18nOf(boolean active, Object... args) {
        return I18n.of(getI18NStateKey(active), args);
    }

    public String formatValue(String positiveColor, String negativeColor, String format) {
        val value = getFormattedNumber(this.value);
        val color = getColor(positiveColor, negativeColor);
        return String.format(color + format + getSuffix(), value);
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
