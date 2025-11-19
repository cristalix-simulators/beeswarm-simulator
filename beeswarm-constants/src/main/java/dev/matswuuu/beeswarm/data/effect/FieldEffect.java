package dev.matswuuu.beeswarm.data.effect;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.FieldEffectContainer;
import lombok.val;

public interface FieldEffect extends StackableEffect {

    @Override
    default String getTexture() {
        return "";
    }

    @Override
    default int getMaxAmount() {
        return -1;
    }

    default EffectContainer getContainer(String field) {
        val container = new FieldEffectContainer()
                .setFieldBuffs(getBuffs())
                .setField(field)
                .setMaxAmount(getMaxAmount())
                .setEffectId(getEffectId())
                .setLocalizedName(getLocalizedName())
                .setTexture(field + "_field")
                .setDuration(getDuration() * 1000)
                .setShouldBeSaved(shouldBeSaved())
                .setRestoringDuration(isRestoringDuration())
                .setTickable(isTickable());
        container.resetTime();
        return container;
    }

}
