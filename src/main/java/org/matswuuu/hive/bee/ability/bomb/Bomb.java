package org.matswuuu.hive.bee.ability.bomb;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.ability.AbstractBoostAbility;
import org.matswuuu.user.Stats;

import java.util.EnumMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Bomb extends AbstractBoostAbility {

    int pollenAmount;
    int pollenBlocks;
    Field.FlowerColor color;

    Bomb(String name, String localizedName, String description,
         int pollenAmount, int pollenBlocks, Field.FlowerColor color) {
        super(name, localizedName, description, AbilityType.POLLEN, 5, 10, Map.of(Stats.BOMB_POLLEN, 0.25));
        this.pollenAmount = pollenAmount;
        this.pollenBlocks = pollenBlocks;
        this.color = color;
    }

}
