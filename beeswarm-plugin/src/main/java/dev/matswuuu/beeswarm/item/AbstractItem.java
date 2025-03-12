package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.utils.ItemUtil;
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

    String localizedName;
    String description;

    long amount;

    protected AbstractItem(AbstractItemBuilder<?, ?> builder) {
        this.name = builder.name;
        this.localizedName = builder.localizedName;
        this.description = builder.description;
    }

    public static abstract class AbstractItemBuilder<C extends AbstractItem, B extends AbstractItemBuilder<C, B>> {

        public B name(String name) {
            this.name = name;
            this.localizedName = I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name);
            this.description = I18NPattern.ITEM_DESCRIPTION_PATTERN.formatted(name);
            return self();
        }

    }

}
