package org.matswuuu.hive.bee.ability.goo;

import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.utils.annotations.JsonCache;

@JsonCache(type = Glob.class, files = "glob")
public final class Glob extends AbstractAbility {

    public Glob(String name, String localizedName, String description) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
    }

}
