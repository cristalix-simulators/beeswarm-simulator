package dev.matswuuu.beeswarm.hive.bee.ability.beamstorm;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeamStorm extends AbstractAbility {

    int baseAmount;

    public BeamStorm(String name, String localizedName, String description,
                     int baseAmount) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
        this.baseAmount = baseAmount;
    }

}
