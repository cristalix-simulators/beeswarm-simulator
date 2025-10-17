package dev.matswuuu.beeswarm.field.sprout;

import dev.matswuuu.beeswarm.data.world.construction.sprout.SproutConstruction;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import gg.cristalix.wada.component.worldtext.data.WorldText;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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
    Collection<? extends AbstractReward> reward;
    WorldText worldText;
    SproutConstruction construction;

    @NonFinal
    private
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

}
