package org.matswuuu.item.craftable.usable.boostitem;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.craftable.usable.DurationalItem;
import org.matswuuu.user.data.Stats;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItem extends DurationalItem implements Effect, UsableItem {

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
