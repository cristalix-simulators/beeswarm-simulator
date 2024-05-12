package org.matswuuu.hive.bee.abilities.boost;

import org.matswuuu.hive.bee.abilities.AbstractBoostAbility;
import org.matswuuu.user.Stats;

import java.util.Map;

public class BoostAbility extends AbstractBoostAbility {

    protected BoostAbility(String name, String localizedName,
                           AbilityType type, double duration, int max, Map<Stats, Double> buffs) {
        super(name, localizedName, type, duration, max, buffs);
    }

}

