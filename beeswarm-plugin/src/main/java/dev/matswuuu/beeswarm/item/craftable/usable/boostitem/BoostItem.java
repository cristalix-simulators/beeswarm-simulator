package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.craftable.usable.DurationalItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoostItem extends DurationalItem implements Effect, UsableItem {

    String effectName;
    Map<Stats, Double> buffs;
    double duration;
    int max = 1;

    Set<String> stop;

    public BoostItem(String name, String localizedName, String description,
                     Map<String, Integer> cost, double duration, Map<String, Double> buffs,
                     Set<String> stop) {
        super(name, localizedName, description, cost, duration);
        this.effectName = name;
        this.buffs = buffs.entrySet().stream()
                .collect(Collectors.toMap(e -> Stats.valueOf(e.getKey()), Map.Entry::getValue));
        this.duration = duration;

        this.stop = stop;
    }

}
