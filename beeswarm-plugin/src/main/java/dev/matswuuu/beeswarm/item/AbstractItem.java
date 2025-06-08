package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractItem {

    final String name;

    long amount;

    protected AbstractItem(AbstractItemBuilder<?, ?> builder) {
        this.name = builder.name;
    }

    public String getLocalizedName() {
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name);
    }

}
