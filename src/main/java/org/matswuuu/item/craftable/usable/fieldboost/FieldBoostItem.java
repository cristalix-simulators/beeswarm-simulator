package org.matswuuu.item.craftable.usable.fieldboost;

import lombok.Getter;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.Stats;

import java.util.Map;

@Getter
public class FieldBoostItem extends UsableItem implements Effect {
    double percent;

    String name;
    Map<Stats, Double> buffs;
    double duration;
    int max;

    public FieldBoostItem(String name, String localizedName, String description, String wordDescription,
                   Map<String, Integer> cost, String channel, double duration, int max, double percent) {
        super(name, localizedName, description, wordDescription, cost, channel, duration);
        this.name = name;
        this.buffs = Map.of(Stats.POLLEN, percent);
        this.duration = duration;
        this.max = max;

        this.percent = percent;
    }

}
