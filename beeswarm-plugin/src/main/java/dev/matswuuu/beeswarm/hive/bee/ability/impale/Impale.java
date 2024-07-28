package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Impale extends AbstractAbility {

    double damagePercent;
    long maxDamage;

    public Impale(String name, String localizedName, String description,
                  double damagePercent, long maxDamage) {
        super(name, localizedName, description, AbilityType.ATTACK, 0);
        this.damagePercent = damagePercent;
        this.maxDamage = maxDamage;
    }

}
