package dev.matswuuu.beeswarm.hive.bee.ability.water;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.time.Duration;

@Jacksonized
@SuperBuilder
public class WaterAbility extends AbstractAbility {

    int flowerBlocks;
    Duration duration;

}
