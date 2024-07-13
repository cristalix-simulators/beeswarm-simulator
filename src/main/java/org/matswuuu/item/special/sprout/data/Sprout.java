package org.matswuuu.item.special.sprout.data;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.matswuuu.field.Field;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Sprout {

    Map<SproutData, Field> active = new HashMap<>();
    String name;
    String localizedName;
    String description;
    long minPollen;
    long maxPollen;
    Set<SproutItem> items;

    @NonFinal
    Collection<Block> blocks;
    @NonFinal
    Location mid;

    public record SproutItem(String itemName, int min, int max, Field.FieldColor color) {
    }

}
