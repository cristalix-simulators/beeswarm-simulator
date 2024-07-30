package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.craftable.usable.TemporalItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoostItem extends TemporalItem implements Effect, UsableItem {

    Map<Stats, Double> buffs;
    Set<String> stop;

    public BoostItem(String name, Map<String, Integer> cost, double duration,
                     Map<Stats, Double> buffs, Set<String> stop) {
        super(name, cost, duration);
        this.buffs = buffs;
        this.stop = stop;
        this.characteristics = buffs.entrySet().stream()
                .map(e -> I18n.of("beeswarm.buff", e.getKey().getName(), Utils.formatNumber(e.getValue() * 100)))
                .toList();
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
