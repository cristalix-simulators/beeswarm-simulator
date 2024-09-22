package dev.matswuuu.beeswarm.hive.bee.ability.beamstorm;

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
public class BeamStorm extends AbstractAbility {

    int baseAmount;

    public static abstract class BeamStormBuilder<C extends BeamStorm, B extends BeamStormBuilder<C, B>>
            extends AbstractAbility.AbstractAbilityBuilder<C, B> {

        public BeamStormBuilder() {
            type(AbilityType.POLLEN);
            duration(0);
        }

    }

}
