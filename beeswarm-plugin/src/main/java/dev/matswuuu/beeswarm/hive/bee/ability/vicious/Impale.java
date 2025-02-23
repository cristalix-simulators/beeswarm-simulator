package dev.matswuuu.beeswarm.hive.bee.ability.vicious;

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

    /**
     * Per vicious bee level
     */
    double damagePercent;
    int minDamage;
    int maxDamage;

    public double getDamagePercent(int beeLevel) {
        return damagePercent * beeLevel;
    }

}
