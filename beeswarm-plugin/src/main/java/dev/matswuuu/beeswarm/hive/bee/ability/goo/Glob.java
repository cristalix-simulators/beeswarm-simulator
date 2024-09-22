package dev.matswuuu.beeswarm.hive.bee.ability.goo;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Glob extends AbstractAbility {

    int radius;

    public static abstract class GlobBuilder<C extends Glob, B extends GlobBuilder<C, B>>
            extends AbstractAbility.AbstractAbilityBuilder<C, B> {

        public GlobBuilder() {
            type(AbilityType.POLLEN);
            duration(0);
        }

    }

}
