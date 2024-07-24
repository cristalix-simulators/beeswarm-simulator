package dev.matswuuu.beeswarm.screen.inventory;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class InventoryItem {

    String name;
    int index;
    String localizedName;
    String description;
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
                    type = Type.EGG;
                    break;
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
