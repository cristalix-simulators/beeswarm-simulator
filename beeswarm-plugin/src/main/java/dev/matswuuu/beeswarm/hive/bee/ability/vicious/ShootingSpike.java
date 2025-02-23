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
public class ShootingSpike extends AbstractAbility {

    /**
     * Per vicious bee level
     */
    int spikes;
    int radius;
    int slowDuration;
    int minDamage;
    int maxDamage;

    public int getSpikes(int beeLevel) {
        return spikes * beeLevel;
    }

}
