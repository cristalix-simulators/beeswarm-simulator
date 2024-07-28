package dev.matswuuu.beeswarm.hive.bee.ability.goo;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Glob extends AbstractAbility {

    int radius;

    public Glob(String name, String localizedName, String description,
                int radius) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
        this.radius = radius;
    }

}
