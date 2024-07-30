package dev.matswuuu.beeswarm.item.craftable.usable;

import dev.matswuuu.beeswarm.item.craftable.CraftableItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class TemporalItem extends CraftableItem {

    double duration;

    public TemporalItem(String name, Map<String, Integer> cost, double duration) {
        super(name, cost);
        this.duration = duration;
    }

}
