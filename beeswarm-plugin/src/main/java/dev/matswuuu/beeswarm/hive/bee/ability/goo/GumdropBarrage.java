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
public class GumdropBarrage extends AbstractAbility {

    int radius;
    int amount;

    public static abstract class GumdropBarrageBuilder<C extends GumdropBarrage, B extends GumdropBarrageBuilder<C, B>>
            extends AbstractAbility.AbstractAbilityBuilder<C, B> {

        public GumdropBarrageBuilder() {
            type(AbilityType.POLLEN);
            duration(0);
        }

    }

}
