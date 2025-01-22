package dev.matswuuu.beeswarm.mod.data.item;

import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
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
    String className;

    @NonFinal
    long amount;

    public Type getType() {
        return Type.getType(className);
    }

    public enum Type {
        OTHER,
        TREAT,
        EGG,
        JELLY;

        public static Type getType(String className) {
            Type type;

            switch (className.toLowerCase()) {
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
