package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.utils.ItemUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractItem {

    final String name;

    String localizedName;
    String inventoryLocalizedName;
    String description;
    List<String> characteristics;

    long amount;

    protected AbstractItem(AbstractItemBuilder<?, ?> builder) {
        this.name = builder.name;
        this.localizedName = builder.localizedName;
        this.inventoryLocalizedName = builder.inventoryLocalizedName;
        this.description = builder.description;
        this.characteristics = builder.characteristics == null ?
                List.of() : builder.characteristics;
    }

    public static abstract class AbstractItemBuilder<C extends AbstractItem, B extends AbstractItemBuilder<C, B>> {

        public List<String> getCharacteristics() {
            return characteristics;
        }

        public B name(String name) {
            this.name = name;
            this.localizedName = ItemUtil.getLocalizedName(name);
            this.inventoryLocalizedName = ItemUtil.getInventoryLocalizedName(name);
            this.description = ItemUtil.getDescription(name);
            return self();
        }

    }

}
