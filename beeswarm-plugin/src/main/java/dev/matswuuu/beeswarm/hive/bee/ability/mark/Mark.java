package dev.matswuuu.beeswarm.hive.bee.ability.mark;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class Mark extends AbstractAbility {

    public static abstract class MarkBuilder<C extends Mark, B extends MarkBuilder<C, B>>
            extends AbstractAbility.AbstractAbilityBuilder<C, B> {

        public MarkBuilder() {
            type(AbilityType.POLLEN);
        }

    }

}
