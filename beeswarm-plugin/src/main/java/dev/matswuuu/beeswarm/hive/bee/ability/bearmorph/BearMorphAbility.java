package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.attribute.description.Describable;
import dev.matswuuu.beeswarm.attribute.description.Described;
import dev.matswuuu.beeswarm.effect.StackableEffect;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.utils.I18nUtil;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BearMorphAbility extends AbstractAbility implements StackableEffect {

    List<MorphingBear> bears;
    @Builder.Default
    int maxAmount = 1;

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public Map<String, Float> getBuffs() {
        return Map.of();
    }

    @Override
    public EffectContainer getContainer() {
        var container = MorphingBearEffectContainer.builder()
                .effectId(getEffectId())
                .texture(getTexture())
                .localizedName(getLocalizedName())
                .bear(RandomUtil.getRandomElement(bears))
                .duration(getDuration())
                .shouldBeSaved(shouldBeSaved())
                .maxAmount(1)
                .build();
        container.resetTime();
        return container;
    }

    public record MorphingBear(String skin, Map<String, Float> buffs) {

    }

}
