package dev.matswuuu.beeswarm.hive.bee.ability.mark;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.utils.annotations.JsonCache;

@JsonCache(files = "mark")
public class Mark extends AbstractAbility {

    public Mark(String name, String localizedName, String description, double duration) {
        super(name, localizedName, description, AbilityType.POLLEN, duration);
    }

}
