package org.matswuuu.item.craftable.usable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.craftable.CraftableItem;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class DurationalItem extends CraftableItem {

    double duration;

    public DurationalItem(String name, String localizedName, String description, String wordDescription,
                          Map<String, Integer> cost, double duration) {
        super(name, localizedName, description, wordDescription, cost);
        this.duration = duration;
    }

}
