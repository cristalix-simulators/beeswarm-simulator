package dev.matswuuu.beeswarm.hive.bee.ability.mark;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class Mark extends AbstractBoostAbility {

    String modelPath;
    double size;
    long perLevelDuration;
    EffectContainer container = new StackableEffectContainer()
            .setMaxAmount(getMaxAmount())
            .setEffectId(getEffectId())
            .setTexture(getTexture())
            .setLocalizedName(getLocalizedName())
            .setBuffs(getBuffs())
            .setDuration(getDuration() * 1000)
            .setRestoringDuration(isRestoringDuration())
            .setShouldBeSaved(shouldBeSaved())
            .setTickable(isTickable());

    @Override
    public boolean isTickable() {
        return false;
    }

    @Override
    public EffectContainer getContainer() {
        container.resetTime();
        return container;
    }

}
