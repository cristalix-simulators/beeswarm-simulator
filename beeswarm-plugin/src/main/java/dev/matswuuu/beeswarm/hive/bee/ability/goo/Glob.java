package dev.matswuuu.beeswarm.hive.bee.ability.goo;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;

//@JsonCache(files = "glob")
public class Glob extends AbstractAbility {

    public Glob(String name, String localizedName, String description) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
    }

}
