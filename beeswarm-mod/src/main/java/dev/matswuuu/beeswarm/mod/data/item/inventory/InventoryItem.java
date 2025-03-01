package dev.matswuuu.beeswarm.mod.data.item.inventory;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItem extends AbstractItem {

    Category category;

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum Category {
        // Порядок расположение влияет на порядок категорий в инвентаре
        ALL(null),

        EGG("basic-egg"),
        TREAT("treat"),
        USABLE("red-extract"),
        OTHER("ticket");

        String texture;
    }

}
