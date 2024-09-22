package dev.matswuuu.beeswarm.hive.bee.ability.boost;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class BoostAbility extends AbstractBoostAbility {

    public static abstract class BoostAbilityBuilder<C extends BoostAbility, B extends BoostAbilityBuilder<C, B>>
            extends AbstractBoostAbility.AbstractBoostAbilityBuilder<C, B> {

//        public B name(String name) {
//            super.name(name);
//
//            var description = I18n.of(I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(name),
//                    getMaxAmount(), get);
//            super.description(description)
//            return self();
//        }

    }

}
