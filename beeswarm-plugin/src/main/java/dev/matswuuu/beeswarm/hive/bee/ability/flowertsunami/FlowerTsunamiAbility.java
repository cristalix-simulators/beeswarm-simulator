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

    int baseAmount;
    int perLevel;

}
