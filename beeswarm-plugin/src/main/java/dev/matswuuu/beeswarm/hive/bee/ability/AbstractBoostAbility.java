package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.data.effect.StackableEffect;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBoostAbility extends AbstractAbility implements StackableEffect {

    Map<String, Stat> buffs;
    int maxAmount;

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

    @Override
    public boolean isRestoringDuration() {
        return true;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

}
