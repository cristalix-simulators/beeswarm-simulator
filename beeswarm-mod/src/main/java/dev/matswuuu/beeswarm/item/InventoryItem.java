package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.screen.inventory.ItemTooltip;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryItem {

    int index;
    String name;
    String localizedName;
    String inventoryLocalizedName;
    String description;
    List<String> characteristics;
    Type type;
    boolean usable;
    boolean repeatable;
    ItemTooltip tooltip;

    @NonFinal
    long amount;
    @NonFinal
    boolean enabled;

    public InventoryItem(int index, String name, String localizedName,
                         String inventoryLocalizedName, String description,
                         List<String> characteristics, Type type, boolean usable,
                         boolean repeatable, long amount) {
        this.index = index;
        this.name = name;
        this.localizedName = localizedName;
        this.inventoryLocalizedName = inventoryLocalizedName;
        this.description = description;
        this.characteristics = characteristics;
        this.type = type;
        this.usable = usable;
        this.repeatable = repeatable;
        this.amount = amount;
        this.tooltip = new ItemTooltip(inventoryLocalizedName, characteristics, description);
    }

    public enum Type {
        OTHER,
        TREAT,
        EGG,
        JELLY;

        public static Type getType(String string) {
            Type type;

            switch (string.toLowerCase()) {
                case "treat":
                    type = Type.TREAT;
                    break;
                case "egg":
                case "certainegg":
                    type = Type.EGG;
                    break;
                case "jelly":
                    type = Type.JELLY;
                    break;
                default:
                    type = OTHER;
            }

            return type;
        }
    }

}
