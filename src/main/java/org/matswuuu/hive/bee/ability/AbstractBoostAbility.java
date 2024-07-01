package org.matswuuu.hive.bee.ability;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.effect.Effect;
import org.matswuuu.user.data.Stats;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBoostAbility extends AbstractAbility implements Effect {

    String effectName;
    Map<Stats, Double> buffs;
    double duration;
    int max;

    protected AbstractBoostAbility(String name, String localizedName, String description, AbilityType type,
                                   double duration, int max, Map<Stats, Double> buffs) {
        super(name, localizedName, description, type, duration);
        this.effectName = name;
        this.buffs = buffs;
        this.duration = duration;
        this.max = max;
    }

}
