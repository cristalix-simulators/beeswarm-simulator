package dev.matswuuu.beeswarm.data.effect;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import lombok.val;

import java.util.Map;

public interface Effect extends Stative {

    String getEffectId();

    String getTexture();

    String getLocalizedName();

    @Override
    default Map<String, Stat> getStats() {
        return getBuffs();
    }

    // TODO: Remove
    Map<String, Stat> getBuffs();

    double getDuration();

    default boolean isRestoringDuration() {
        return false;
    }

    default boolean shouldBeSaved() {
        return true;
    }

    default boolean isTickable() {
        return true;
    }

    default EffectContainer getContainer() {
        val container = new EffectContainer()
                .setEffectId(getEffectId())
                .setTexture(getTexture())
                .setLocalizedName(getLocalizedName())
                .setBuffs(getStats())
                .setDuration(getDuration() * 1000)
                .setRestoringDuration(isRestoringDuration())
                .setShouldBeSaved(shouldBeSaved())
                .setTickable(isTickable());
        container.resetTime();
        return container;
    }

}
