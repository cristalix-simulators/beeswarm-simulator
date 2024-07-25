package dev.matswuuu.beeswarm.hive.bee.ability.boost;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import dev.matswuuu.beeswarm.user.data.Stats;

import java.util.Map;

//@JsonCache(files = "boost")
public class BoostAbility extends AbstractBoostAbility {

    public BoostAbility(String name, String localizedName, String description,
                        AbilityType type, double duration, int max, Map<Stats, Double> buffs) {
        super(name,
                localizedName,
                I18n.of(jsonObject.get("description").getAsString(),
                        max, value, (int) duration),
                type,
                duration,
                max,
                buffs);
        var value = buffs.values().stream()
                .map(v -> STR."\{(int) (v * 100)}%")
                .findFirst()
                .orElse(null);
        var description = I18n.of(jsonObject.get("description").getAsString(),
                max, value, (int) duration);
    }

    @Override
    public String getEffectId() {
        return name;
    }

}

