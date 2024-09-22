package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.PersistenceCreator;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class MorphingBearEffectContainer extends EffectContainer {

    BearMorphAbility.MorphingBear bear;

    @PersistenceCreator
    public MorphingBearEffectContainer(String effectId,
                                       String texture,
                                       String localizedName,
                                       double duration,
                                       long start,
                                       long end,
                                       BearMorphAbility.MorphingBear bear) {
        super(effectId, texture, localizedName, bear.buffs(), duration, start, end);
        this.bear = bear;
    }

    public static abstract class MorphingBearEffectContainerBuilder<C extends MorphingBearEffectContainer, B extends MorphingBearEffectContainerBuilder<C, B>>
            extends EffectContainerBuilder<C, B> {

        public B bear(BearMorphAbility.MorphingBear bear) {
            this.bear = bear;
            super.buffs(bear.buffs());
            return self();
        }

    }

}
