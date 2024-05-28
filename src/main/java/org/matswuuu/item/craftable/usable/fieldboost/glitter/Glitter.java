package org.matswuuu.item.craftable.usable.fieldboost.glitter;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldBoostItem;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Glitter extends FieldBoostItem implements UsableItem {

    public Glitter(String name, String localizedName, String description,
                    Map<String, Integer> cost, double duration, double percent) {
        super(name, localizedName, description, cost, "glitter_boost", duration, 1, percent);
    }

}
