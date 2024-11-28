package dev.matswuuu.beeswarm.field.sprout;

import dev.matswuuu.beeswarm.data.world.construction.sprout.SproutConstruction;
import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.util.*;

@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprout {

    long timeCreated = System.currentTimeMillis();
    Map<UUID, Long> collected = new HashMap<>();
    String name;
    UUID summoner;
    long required;
    Set<SproutItem> items;
    WorldText worldText;

    SproutConstruction construction;

    public record SproutItem(String itemName, Field.FieldColor color, int min, int max) {
    }

}
