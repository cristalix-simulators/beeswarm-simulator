package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBoostAbility extends AbstractAbility implements Effect {

    Map<Stats, Double> buffs;
    int max;

    protected AbstractBoostAbility(String name, String localizedName, String description, AbilityType type,
                                   double duration, int max, Map<Stats, Double> buffs) {
        super(name, localizedName, description, type, duration);
        this.buffs = buffs;
        this.max = max;
    }

    @Override
    public String getEffectName() {
        return name;
    }

    @Override
    public double getDuration() {
        return duration;
    }

}
