package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.sprukkit.library.util.I18n;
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

    @NonFinal
    float value;

    protected Stat(String name, float defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    abstract public String getI18NStateKey(boolean active);

    public String getI18NKey() {
        return I18NPattern.STAT_LOCALIZED_NAME_PATTERN
                .formatted(name.replace("_", "-").toLowerCase());
    }

    public String i18nOf(boolean active, Object... args) {
        return I18n.of(getI18NStateKey(active), args);
    }

    public void sum(float value) {
        this.value += value;
    }

    @SneakyThrows
    @Override
    public Stat clone() {
        return SerializationUtils.clone(this);
    }

}
