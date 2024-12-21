package dev.matswuuu.beeswarm.field.sprout;

import dev.matswuuu.beeswarm.data.world.construction.sprout.SproutConstruction;
import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.util.*;

@Builder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprout {

    Map<UUID, Long> collected = new HashMap<>();
    long removeTime;
    String name;
    UUID summoner;
    long required;
    Set<SproutItem> items;
    WorldText worldText;
    SproutConstruction construction;

    @NonFinal
    long total;

    public void addCollected(UUID playerId, long pollen) {
        collected.merge(playerId, pollen, Long::sum);
        total += pollen;
    }

    public record SproutItem(String itemName, Field.FieldColor color, int min, int max) {
    }

}
