package org.matswuuu.hive.bee.ability.mark;

import org.matswuuu.hive.bee.ability.AbstractAbility;

public final class Mark extends AbstractAbility {

    public Mark(String name, String localizedName, String description, double duration) {
        super(name, localizedName, description, AbilityType.POLLEN, duration);
    }

}
