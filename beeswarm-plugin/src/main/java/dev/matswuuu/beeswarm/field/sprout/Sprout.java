package dev.matswuuu.beeswarm.field.sprout;

import dev.matswuuu.beeswarm.data.world.construction.sprout.SproutConstruction;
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

    Map<UUID, Long> collectedPollenMap = new HashMap<>();
    String field;
    long removeTime;
    String name;
    UUID summoner;
    long health;
    Collection<SproutRewardItem> reward;
    WorldText worldText;
    SproutConstruction construction;

    @NonFinal
    long total;

    public void addCollected(UUID playerId, long pollen) {
        if (total >= health) return;

        if (pollen + total >= health) {
            collectedPollenMap.merge(playerId, health - total, Long::sum);
            total = health;
        } else {
            collectedPollenMap.merge(playerId, pollen, Long::sum);
            total += pollen;
        }
    }

    public record SproutRewardItem(String itemName, int min,
                                   int max, double probability) {
    }

}
