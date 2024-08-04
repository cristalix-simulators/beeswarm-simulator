package dev.matswuuu.beeswarm.hive.bee.ability.boost;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.sprukkit.library.util.I18n;

import java.util.Map;

public class BoostAbility extends AbstractBoostAbility {

    public BoostAbility(String name, String localizedName, String description,
                        AbilityType type, double duration, int maxAmount, Map<Stats, Double> buffs) {
        super(name,
                localizedName,
                I18n.of(
                        description,
                        maxAmount,
                        (int) (buffs.values().toArray(Number[]::new)[0].doubleValue() * 100) + "%",
                        duration),
                type,
                duration,
                maxAmount,
                buffs);
    }

}
