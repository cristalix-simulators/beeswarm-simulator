package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.Map;

@SuperBuilder
public class MorphingBearEffectContainer extends StackableEffectContainer {

    @PersistenceCreator
    public MorphingBearEffectContainer(String effectId,
                                       String texture,
                                       String localizedName,
                                       Map<String, Float> buffs,
                                       double duration,
                                       boolean isRestoringDuration,
                                       long start,
                                       long end,
                                       int maxAmount) {
        super(effectId, texture, localizedName, buffs, duration, isRestoringDuration, start, end, maxAmount);
    }

}
