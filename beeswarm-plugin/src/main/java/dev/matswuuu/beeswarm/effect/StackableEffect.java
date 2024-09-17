package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;

public interface StackableEffect extends Effect {

    int getMaxAmount();

    @Override
    default EffectContainer getContainer() {
        var container = StackableEffectContainer.builder()
                .effectId(getEffectId())
                .texture(getTexture())
                .localizedName(getLocalizedName())
                .buffs(getBuffs())
                .duration(getDuration())
                .maxAmount(getMaxAmount())
                .shouldBeSaved(shouldBeSaved())
                .build();
        container.resetTime();
        return container;
    }

}
