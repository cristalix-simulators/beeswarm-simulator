package dev.matswuuu.beeswarm.data.effect;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.StackableEffectContainer;
import lombok.val;

public interface StackableEffect extends Effect {

    int getMaxAmount();

    @Override
    default EffectContainer getContainer() {
        val container = new StackableEffectContainer()
                .setMaxAmount(getMaxAmount())
                .setEffectId(getEffectId())
                .setTexture(getTexture())
                .setLocalizedName(getLocalizedName())
                .setBuffs(getBuffs())
                .setDuration(getDuration() * 1000)
                .setRestoringDuration(isRestoringDuration())
                .setShouldBeSaved(shouldBeSaved())
                .setTickable(isTickable());
        container.resetTime();
        return container;
    }

}
