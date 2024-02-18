package org.matswuuu.hive.bee.token.mark;

import org.matswuuu.hive.bee.token.Ability;

public abstract class Mark extends Ability {
    public Mark(String name) {
        super(name, AbilityType.POLLEN, 5);
    }
}
