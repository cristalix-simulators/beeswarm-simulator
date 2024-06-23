package org.matswuuu.hive.bee.ability.beamstorm;

import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.utils.annotations.JsonCache;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

public class BeamStorm extends AbstractAbility {

    public BeamStorm(String name, String localizedName, String description) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
    }

}
