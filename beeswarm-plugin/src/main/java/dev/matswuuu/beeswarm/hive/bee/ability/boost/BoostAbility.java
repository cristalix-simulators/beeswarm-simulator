package dev.matswuuu.beeswarm.hive.bee.ability.boost;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import dev.matswuuu.beeswarm.user.data.Stats;

import java.util.Map;

//@JsonCache(files = "boost")
public class BoostAbility extends AbstractBoostAbility {

    public BoostAbility(String name, String localizedName, String description,
                        AbilityType type, double duration, int max, Map<Stats, Double> buffs) {
        super(name, localizedName, description, type, duration, max, buffs);
    }

    @Override
    public String getEffectId() {
        return name;
    }

}

