package org.matswuuu.hive.bee.ability.goo;

import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.utils.annotations.JsonCache;

@JsonCache(type = GumdropBarrage.class, files = "gumdropBarrage")
public final class GumdropBarrage extends AbstractAbility {

    public GumdropBarrage(String name, String localizedName, String description) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
    }

}
