package dev.matswuuu.beeswarm.hive.bee.ability.boost;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.sprukkit.library.util.I18n;

import java.util.Map;

//@JsonCache(files = "boost")
public class BoostAbility extends AbstractBoostAbility {

    public BoostAbility(String name, String localizedName, String description,
                        AbilityType type, double duration, int max, Map<Stats, Double> buffs) {
        super(name,
                localizedName,
                I18n.of(
                        description,
                        max,
                        buffs.values().stream()
                                .map(v -> STR."\{(int) (v * 100)}%")
                                .findFirst()
                                .orElse(null),
                        (int) duration),
                type,
                duration,
                max,
                buffs);
    }

    @Override
    public String getEffectId() {
        return name;
    }

}

