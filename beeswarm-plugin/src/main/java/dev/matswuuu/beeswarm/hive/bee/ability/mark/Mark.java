package dev.matswuuu.beeswarm.hive.bee.ability.mark;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class Mark extends AbstractBoostAbility {

    EffectContainer container = StackableEffectContainer.builder()
            .effectId(getEffectId())
            .texture(getTexture())
            .localizedName(getLocalizedName())
            .buffs(getBuffs())
            .duration(getDuration())
            .isRestoringDuration(isRestoringDuration())
            .shouldBeSaved(shouldBeSaved())
            .maxAmount(getMaxAmount())
            .build();

    @Override
    public EffectContainer getContainer() {
        container.resetTime();
        return container;
    }

}
