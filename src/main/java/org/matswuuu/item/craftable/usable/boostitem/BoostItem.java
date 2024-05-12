package org.matswuuu.item.craftable.usable.boostitem;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.craftable.usable.DurationalItem;
import org.matswuuu.user.Stats;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItem extends DurationalItem implements Effect, UsableItem {

    String effectName;
    Map<Stats, Double> buffs;
    double duration;
    int max = 1;

    Set<String> stop;

    public BoostItem(String name, String localizedName, String description,
                     Map<String, Integer> cost, double duration, Map<Stats, Double> buffs,
                     Set<String> stop) {
        super(name, localizedName, description, cost, duration);
        this.effectName = name;
        this.buffs = buffs;
        this.duration = duration;

        this.stop = stop;
    }

}
