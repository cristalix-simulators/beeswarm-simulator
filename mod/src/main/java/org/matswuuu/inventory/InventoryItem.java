package org.matswuuu.inventory;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class InventoryItem {
    final String name;
    final int index;
    final String localizedName;
    final String description;
    final Type type;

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
