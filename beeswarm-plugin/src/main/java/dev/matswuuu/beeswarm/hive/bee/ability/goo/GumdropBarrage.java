package dev.matswuuu.beeswarm.hive.bee.ability.goo;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GumdropBarrage extends AbstractAbility {

    int radius;
    int amount;

    public GumdropBarrage(String name, String localizedName, String description,
                          int radius, int amount) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
        this.radius = radius;
        this.amount = amount;
    }

}
