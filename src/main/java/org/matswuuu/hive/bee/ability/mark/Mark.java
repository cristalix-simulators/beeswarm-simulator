package org.matswuuu.hive.bee.ability.mark;

import org.matswuuu.hive.bee.ability.AbstractAbility;

public final class Mark extends AbstractAbility {

    public Mark(String name, String localizedName, double duration) {
        super(name, localizedName, AbilityType.POLLEN, duration);
    }

}
