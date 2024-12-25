package dev.matswuuu.beeswarm.field.sprout;

import dev.matswuuu.beeswarm.data.world.construction.sprout.SproutConstruction;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.util.*;

@Builder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprout {

    Map<UUID, Long> collected = new HashMap<>();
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
        collected.merge(playerId, pollen, Long::sum);
        total += pollen;
    }

    public record SproutRewardItem(String itemName, int min,
                                   int max, double probability)  {
    }

}
