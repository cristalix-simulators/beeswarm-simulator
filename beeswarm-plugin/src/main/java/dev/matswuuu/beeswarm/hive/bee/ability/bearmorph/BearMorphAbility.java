package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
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
        var container = MorphingBearEffectContainer.builder()
                .effectId(getEffectId())
                .texture(getTexture())
                .localizedName(getLocalizedName())
                .buffs(getBuffs())
                .duration(getDuration())
                .isRestoringDuration(isRestoringDuration())
                .shouldBeSaved(shouldBeSaved())
                .maxAmount(getMaxAmount())
                .build();
        container.resetTime();
        return container;
    }

}
