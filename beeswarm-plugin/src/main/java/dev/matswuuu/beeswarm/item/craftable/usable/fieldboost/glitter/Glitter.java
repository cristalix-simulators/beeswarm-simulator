package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.glitter;

import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Glitter extends FieldBoostItem {

    public Glitter(String name, Map<String, Integer> cost,
                   double duration, double percent) {
        super(name, cost, "glitter-boost", duration, percent);
    }

}
