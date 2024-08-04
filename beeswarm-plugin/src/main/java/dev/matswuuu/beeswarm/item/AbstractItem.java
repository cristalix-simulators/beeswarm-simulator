package dev.matswuuu.beeswarm.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractItem {

    final String name;

    String localizedName;
    String inventoryLocalizedName;
    String description;
    List<String> characteristics = List.of();

    long amount;

    protected AbstractItem(String name) {
        this.name = name;
        this.localizedName = "beeswarm.item." + name + ".localized-name";
        this.inventoryLocalizedName = "beeswarm.item." + name + ".inventory-localized-name";
        this.description = "beeswarm.item." + name + ".description";
    }

}
