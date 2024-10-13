package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;

public interface FieldEffect extends StackableEffect {

    @Override
    default String getTexture() {
        throw new UnsupportedOperationException("Not supported.");
    }

    @Override
    default int getMaxAmount() {
        return -1;
    }

    default EffectContainer getContainer(String field) {
        var container = FieldEffectContainer.builder()
                .effectId(getEffectId())
                .localizedName(getLocalizedName())
                .fieldBuffs(getBuffs())
                .duration(getDuration())
                .shouldBeSaved(shouldBeSaved())
                .isRestoringDuration(isRestoringDuration())
                .maxAmount(getMaxAmount())
                .field(field)
                .build();
        container.resetTime();
        return container;
    }

}
