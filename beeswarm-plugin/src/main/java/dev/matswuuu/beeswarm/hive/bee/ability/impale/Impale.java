package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.utils.annotations.JsonCache;

@JsonCache(files = "impale")
public class Impale extends AbstractAbility {

    public Impale(String name, String localizedName, String description) {
        super(name, localizedName, description, AbilityType.ATTACK, 0);
    }

}
