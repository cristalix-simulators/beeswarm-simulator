package org.matswuuu.inventory;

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

    public enum Type {
        OTHER, TREAT, EGG, USABLE;

        public static Type getType(String string) {
            Type type;

            switch (string.toLowerCase()) {
                case "treat":
                    type = Type.TREAT;
                    break;
                case "egg":
                    type = Type.EGG;
                    break;
                case "glitter":
                case "diceitem":
                case "boostitem":
                    type = Type.USABLE;
                    break;
                default:
                    type = OTHER;
            }

            return type;
        }
    }
}
