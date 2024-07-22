package dev.matswuuu.beeswarm.item.special.sprout.data;

import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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
