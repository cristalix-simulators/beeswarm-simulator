package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.user.data.Stats;

import java.util.Map;

public interface Effect {

    String getEffectId();

    String getTexture();

    String getLocalizedName();

    Map<Stats, Double> getBuffs();

    double getDuration();

    default boolean shouldBeSaved() {
        return true;
    }

    default EffectContainer getContainer() {
        var container = EffectContainer.builder()
                .effectId(getEffectId())
                .texture(getTexture())
                .localizedName(getLocalizedName())
                .buffs(getBuffs())
                .duration(getDuration())
                .shouldBeSaved(shouldBeSaved())
                .build();
        container.resetTime();
        return container;
    }

}
