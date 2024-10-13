package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.effect.StackableEffect;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.annotation.Persistent;
import org.springframework.data.annotation.Transient;

import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBoostAbility extends AbstractAbility implements StackableEffect {

    Map<Stats, Float> buffs;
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
