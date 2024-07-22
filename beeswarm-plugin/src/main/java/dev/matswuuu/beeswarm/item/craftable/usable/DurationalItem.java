package dev.matswuuu.beeswarm.item.craftable.usable;

import dev.matswuuu.beeswarm.item.craftable.CraftableItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class DurationalItem extends CraftableItem {

    double duration;

    public DurationalItem(String name, String localizedName, String description,
                          Map<String, Integer> cost, double duration) {
        super(name, localizedName, description, cost);
        this.duration = duration;
    }

}
