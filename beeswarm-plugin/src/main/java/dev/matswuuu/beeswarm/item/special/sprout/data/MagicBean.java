package dev.matswuuu.beeswarm.item.special.sprout.data;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MagicBean extends AbstractItem implements UsableItem {

    ProbabilityMap<String> sprouts;

    public MagicBean(String name, String localizedName, String description, ProbabilityMap<String> sprouts) {
        super(name, localizedName, description);
        this.sprouts = sprouts;
    }

}
