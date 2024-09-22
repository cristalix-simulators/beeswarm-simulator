package dev.matswuuu.beeswarm.hive.bee.ability.impale;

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
public class Impale extends AbstractAbility {

    double damagePercent;
    long maxDamage;

    public static abstract class ImpaleBuilder<C extends Impale, B extends ImpaleBuilder<C, B>>
            extends AbstractAbility.AbstractAbilityBuilder<C, B> {

        public ImpaleBuilder() {
            type(AbilityType.ATTACK);
            duration(0);
        }

    }

}
