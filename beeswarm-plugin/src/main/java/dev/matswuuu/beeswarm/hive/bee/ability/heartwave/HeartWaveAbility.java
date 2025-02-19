package dev.matswuuu.beeswarm.hive.bee.ability.heartwave;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HeartWaveAbility extends AbstractAbility {

    int size;
    int bond;

    public int getSize(int beeLevel) {
        return Math.max(1, beeLevel / size);
    }

    public int getBond(int beeLevel) {
        return bond * beeLevel;
    }

}
