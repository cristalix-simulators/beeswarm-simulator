package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BearMorphAbility extends AbstractBoostAbility {

    String skin;

    @Override
    public EffectContainer getContainer() {
        var container = new StackableEffectContainer()
                .setMaxAmount(getMaxAmount())
                .setEffectId(getEffectId())
                .setTexture(getTexture())
                .setLocalizedName(getLocalizedName())
                .setBuffs(getBuffs())
                .setDuration(getDuration() * 1000)
                .setRestoringDuration(isRestoringDuration())
                .setShouldBeSaved(shouldBeSaved());
        container.resetTime();
        return container;
    }

}
