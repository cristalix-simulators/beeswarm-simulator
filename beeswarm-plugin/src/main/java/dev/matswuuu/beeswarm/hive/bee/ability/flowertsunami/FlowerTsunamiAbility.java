package dev.matswuuu.beeswarm.hive.bee.ability.flowertsunami;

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
public class FlowerTsunamiAbility extends AbstractAbility {

    double baseRadius;
    double radiusPerLevel;
    double baseDuration;
    double durationPerLevel;

    public double getRadius(int beeLevel) {
        return (baseRadius + radiusPerLevel * beeLevel) / 2;
    }

    public long getDuration(int beeLevel) {
        return (long) ((baseDuration + durationPerLevel * beeLevel) * 1_000);
    }

}
