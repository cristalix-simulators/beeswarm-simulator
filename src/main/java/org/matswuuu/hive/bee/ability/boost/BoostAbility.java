package org.matswuuu.hive.bee.ability.boost;

import org.matswuuu.hive.bee.ability.AbstractBoostAbility;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.annotations.JsonCache;

import java.util.Map;

@JsonCache(type = BoostAbility.class, files = "boost")
public class BoostAbility extends AbstractBoostAbility {

    public BoostAbility(String name, String localizedName, String description,
                        AbilityType type, double duration, int max, Map<Stats, Double> buffs) {
        super(name, localizedName, description, type, duration, max, buffs);
    }

}

