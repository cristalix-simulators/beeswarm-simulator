package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.PersistenceCreator;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class MorphingBearEffectContainer extends StackableEffectContainer {

    BearMorphAbility.MorphingBear bear;

    @PersistenceCreator
    public MorphingBearEffectContainer(String effectId,
                                       String texture,
                                       String localizedName,
                                       double duration,
                                       long start,
                                       long end,
                                       int maxAmount,
                                       BearMorphAbility.MorphingBear bear) {
        super(effectId, texture, localizedName, bear.buffs(), duration, false, start, end, maxAmount);
        this.bear = bear;
    }

    public static abstract class MorphingBearEffectContainerBuilder<C extends MorphingBearEffectContainer, B extends MorphingBearEffectContainerBuilder<C, B>>
            extends StackableEffectContainerBuilder<C, B> {

        public B bear(BearMorphAbility.MorphingBear bear) {
            this.bear = bear;
            super.buffs(bear.buffs());
            return self();
        }

    }

}
