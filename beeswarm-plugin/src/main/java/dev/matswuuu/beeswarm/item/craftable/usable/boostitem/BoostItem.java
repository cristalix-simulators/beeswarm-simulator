package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.craftable.usable.TemporalItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoostItem extends TemporalItem implements Effect, UsableItem {

    Map<Stats, Double> buffs;
    Set<String> stop;

    public BoostItem(String name, String localizedName, String description,
                     Map<String, Integer> cost, double duration, Map<Stats, Double> buffs,
                     Set<String> stop) {
        super(name, localizedName, description, cost, duration);
        this.buffs = buffs;
        this.stop = stop;
    }

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public int getMax() {
        return 1;
    }

}
