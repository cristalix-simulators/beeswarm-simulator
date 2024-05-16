package org.matswuuu.hive.bee.abilities.impale;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.abilities.AbstractAbility;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Impale extends AbstractAbility {

    int baseDamage;
    int giftedDamage;

    public Impale(String name, String localizedName, int baseDamage, int giftedDamage) {
        super(name, localizedName, AbilityType.ATTACK, 0);
        this.baseDamage = baseDamage;
        this.giftedDamage = giftedDamage;
    }

}
