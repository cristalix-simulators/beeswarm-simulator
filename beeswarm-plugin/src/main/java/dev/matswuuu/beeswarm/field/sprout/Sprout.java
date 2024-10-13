package dev.matswuuu.beeswarm.field.sprout;

import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.Block;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.util.*;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprout {

    long timeCreated = System.currentTimeMillis();
    Map<UUID, Long> collected = new HashMap<>();
    Collection<Block> blocks = new HashSet<>();
    String name;
    UUID summoner;
    long required;
    Set<SproutItem> items;
    Location mid;
    WorldText worldText;

    public record SproutItem(String itemName, Field.FieldColor color, int min, int max) {
    }

}
