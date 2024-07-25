package dev.matswuuu.beeswarm.hive.bee.ability.bomb;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

//@JsonCache(files = "bomb")
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bomb extends AbstractBoostAbility {

    int pollenAmount;
    int pollenBlocks;
    Field.FlowerColor color;

    public Bomb(String name, String localizedName, String description,
                int pollenAmount, int pollenBlocks, Field.FlowerColor color) {
        super(name, localizedName, description, AbilityType.POLLEN, 5, 10, Map.of(Stats.BOMB_POLLEN, 0.25));
        this.pollenAmount = pollenAmount;
        this.pollenBlocks = pollenBlocks;
        this.color = color;
    }

    @Override
    public String getEffectId() {
        return name;
    }

}
