package dev.matswuuu.beeswarm.item.special.magicbean;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MagicBean extends AbstractItem implements UsableItem {

    ProbabilityMap<String> sprouts;

    public MagicBean(String name, Map<String, Double> sprouts) {
        super(name);
        this.sprouts = new ProbabilityMap<>(sprouts);
    }

}
