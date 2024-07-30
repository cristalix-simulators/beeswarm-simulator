package dev.matswuuu.beeswarm.screen.inventory;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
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

    @NonFinal
    int amount;
    @NonFinal
    boolean enabled;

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
