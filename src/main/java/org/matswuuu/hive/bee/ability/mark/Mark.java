package org.matswuuu.hive.bee.ability.mark;

import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.utils.annotations.JsonCache;

@JsonCache(type = Mark.class, files = "mark")
public final class Mark extends AbstractAbility {

    public Mark(String name, String localizedName, String description, double duration) {
        super(name, localizedName, description, AbilityType.POLLEN, duration);
    }

}
