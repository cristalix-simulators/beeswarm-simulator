package dev.matswuuu.beeswarm.hive.bee.ability.triangulate;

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
public class TriangulationAbility extends AbstractAbility {

    int pollen;
    int pollenPerLevel;

}
