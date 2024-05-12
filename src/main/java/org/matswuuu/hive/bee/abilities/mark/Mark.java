package org.matswuuu.hive.bee.abilities.mark;

import org.matswuuu.hive.bee.abilities.AbstractAbility;

public class Mark extends AbstractAbility {

    public Mark(String name, String localizedName, double duration) {
        super(name, localizedName, AbilityType.POLLEN, duration);
    }

}
