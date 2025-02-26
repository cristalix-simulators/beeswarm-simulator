package dev.matswuuu.beeswarm.mod.data.item;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItem {

    String name;
    String localizedName;
    String description;
    List<String> characteristics;
    Category category;

    @NonFinal
    long amount;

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
