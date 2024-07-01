package org.matswuuu.item.craftable.usable.fieldboost;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.craftable.usable.DurationalItem;
import org.matswuuu.user.data.Stats;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldBoostItem extends DurationalItem implements InventoryItem, Effect {

    double percent;

    String effectName;
    Map<Stats, Double> buffs;
    double duration;
    int max;

    public FieldBoostItem(String name, String localizedName, String description,
                          Map<String, Integer> cost, String effectName,
                          double duration, int max, double percent) {
        super(name, localizedName, description, cost, duration);
        this.effectName = effectName;
        this.buffs = Map.of(Stats.POLLEN, percent);
        this.duration = duration;
        this.max = max;

        this.percent = percent;
    }

}
