package org.matswuuu.hive.bee.ability.impale;

import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.utils.annotations.JsonCache;

@JsonCache(type = Impale.class, files = "impale")
public final class Impale extends AbstractAbility {

    public Impale(String name, String localizedName, String description) {
        super(name, localizedName, description, AbilityType.ATTACK, 0);
    }

}
