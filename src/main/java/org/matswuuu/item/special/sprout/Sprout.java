package org.matswuuu.item.special.sprout;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.matswuuu.field.Field;
import org.matswuuu.utils.Pair;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Sprout {

    Map<SproutData, Field> active = new HashMap<>();
    String name;
    String localizedName;
    String description;
    List<Block> blocks;
    Location mid;
    long minPollen;
    long maxPollen;
    Set<SproutItem> items;

    public record SproutItem(String itemName, int min, int max, Field.FieldColor color) {
    }

}
