package dev.matswuuu.beeswarm.stat.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.stat.StatName;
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

    abstract public String getI18NStateKey(boolean active);

    public float getDisplayValue() {
        return value - defaultValue;
    }

    public String getI18NKey() {
        return I18NPattern.STAT_LOCALIZED_NAME_PATTERN.formatted(name.toLowerCase());
    }

    public String i18nOf(boolean active, Object... args) {
        return I18n.of(getI18NStateKey(active), args);
    }

    public void sum(float value) {
        this.value += value;
//        if (this.value < 1 && name.equals(StatName.POLLEN)) this.value = 1;
    }

    @SneakyThrows
    @Override
    public Stat clone() {
        return SerializationUtils.clone(this);
    }

}
