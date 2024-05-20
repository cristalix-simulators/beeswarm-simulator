package org.matswuuu.hive.bee.ability.impale;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.ability.AbstractAbility;

public final class Impale extends AbstractAbility {

    public Impale(String name, String localizedName) {
        super(name, localizedName, AbilityType.ATTACK, 0);
    }

}
