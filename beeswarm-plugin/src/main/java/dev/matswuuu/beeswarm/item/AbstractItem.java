package dev.matswuuu.beeswarm.item;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractItem {

    final String name;

    String localizedName;
    String inventoryLocalizedName;
    String description;
    List<String> characteristics = List.of();

    protected AbstractItem(String name) {
        this.name = name;
        this.localizedName = "beeswarm.item." + name + ".localized-name";
        this.inventoryLocalizedName = "beeswarm.item." + name + ".inventory-localized-name";
        this.description = "beeswarm.item." + name + ".description";
    }

}
