package dev.matswuuu.beeswarm.data.stat;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.egg.CertainEgg;
import dev.matswuuu.beeswarm.data.item.egg.Egg;
import dev.matswuuu.beeswarm.data.item.equipable.ArmorItem;
import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.StardustItem;
import dev.matswuuu.beeswarm.data.item.jelly.Jelly;
import dev.matswuuu.beeswarm.data.item.treat.Treat;
import dev.matswuuu.beeswarm.data.item.usable.*;
import dev.matswuuu.beeswarm.data.item.usable.field.DiceItem;
import dev.matswuuu.beeswarm.data.item.usable.field.Glitter;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.beeswarm.util.StatFormatter;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class Stat {

    public static final Map<String, Class<?>> TYPE_MAP = new HashMap<>();

    static {
        TYPE_MAP.put("countable", CountableStat.class);
        TYPE_MAP.put("percentage", PercentageStat.class);
        TYPE_MAP.put("progressive", ProgressiveStat.class);
    }

    public static String getType(Class<?> statClass) {
        return TYPE_MAP.entrySet().stream()
                .filter(e -> e.getValue().equals(statClass))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("No stat for %s", statClass)))
                .getKey();
    }

    String name;
    float value;

    public Stat(String name, float value) {
        this.name = name;
        this.value = value;
    }

    abstract public Stat copy();

    abstract public String getSuffix();

    abstract public float getFormattedNumber(float value);

    abstract public String getI18NStateKey(boolean active);

    abstract public String getI18n(String color);

    protected String getColor(String positiveColor, String negativeColor) {
        return StatFormatter.getColor(value, positiveColor, negativeColor);
    }

    public void sum(float value) {
        this.value += value;
    }

//    public float getDisplayValue() {
//        return value - defaultSValue;
//    }

    public String getLocalizedName() {
        return String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, name.toLowerCase());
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

//    public String formatValue() {
//        return formatValue(value - defaultValue);
//    }

//    public String getLocalizedStat() {
//        var color = getColor("§a", "§c");
//        var value = getFormattedNumber();
//        val formatted = color + value + getSuffix();
//        return I18n.of(I18N.BEESWARM_KEY_VALUE, getLocalizedName(), formatted);
//    }

    public String getI18n() {
        val color = getColor("§a", "§c");
        return getI18n(color);
    }

}
