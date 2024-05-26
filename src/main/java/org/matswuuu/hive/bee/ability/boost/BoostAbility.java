package org.matswuuu.hive.bee.ability.boost;

import org.matswuuu.hive.bee.ability.AbstractBoostAbility;
import org.matswuuu.user.Stats;

import java.util.Map;

public class BoostAbility extends AbstractBoostAbility {

    protected BoostAbility(String name, String localizedName, String description,
                           AbilityType type, double duration, int max, Map<Stats, Double> buffs) {
        super(name, localizedName, description, type, duration, max, buffs);
    }

}

