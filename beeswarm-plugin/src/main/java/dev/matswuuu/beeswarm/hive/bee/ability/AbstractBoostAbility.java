package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.effect.StackableEffect;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBoostAbility extends AbstractAbility implements StackableEffect {

    Map<Stats, Double> buffs;
    int maxAmount;
    boolean shouldBeSaved = false;

    protected AbstractBoostAbility(String name, String localizedName, String description,
                                   AbilityType type, double duration, int maxAmount, Map<Stats, Double> buffs) {
        super(name, localizedName, description, type, duration);
        this.buffs = buffs;
        this.maxAmount = maxAmount;
    }

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

}
