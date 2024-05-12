package org.matswuuu.hive.bee.abilities.bomb;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.abilities.AbstractBoostAbility;
import org.matswuuu.user.Stats;

import java.util.EnumMap;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Bomb extends AbstractBoostAbility {

    int pollenAmount;
    int pollenBlocks;
    Field.FlowerColor color;

    Bomb(String name, String localizedName,
         int pollenAmount, int pollenBlocks, Field.FlowerColor color) {
        super(name, localizedName, AbilityType.POLLEN, 5, 10, new EnumMap<>(Stats.class) {{
            put(Stats.BOMB_POLLEN, 0.25);
        }});
        this.pollenAmount = pollenAmount;
        this.pollenBlocks = pollenBlocks;
        this.color = color;
    }

}
