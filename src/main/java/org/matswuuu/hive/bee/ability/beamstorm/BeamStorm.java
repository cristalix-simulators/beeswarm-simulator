package org.matswuuu.hive.bee.ability.beamstorm;

import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.utils.annotations.JsonCache;

@JsonCache(type = BeamStorm.class, files = "beamStorm")
public final class BeamStorm extends AbstractAbility {

    public BeamStorm(String name, String localizedName, String description) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
    }

}
