package dev.matswuuu.beeswarm.hive.bee.ability.tokenlink;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class TokenLink extends AbstractAbility {

    public static abstract class TokenLinkBuilder<C extends TokenLink, B extends TokenLinkBuilder<C, B>>
            extends AbstractAbility.AbstractAbilityBuilder<C, B> {

        public TokenLinkBuilder() {
            type(AbilityType.POLLEN);
            duration(0);
        }

    }

}
