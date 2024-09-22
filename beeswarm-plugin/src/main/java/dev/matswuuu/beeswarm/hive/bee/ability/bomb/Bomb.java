package dev.matswuuu.beeswarm.hive.bee.ability.bomb;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bomb extends AbstractBoostAbility {

    int pollenAmount;
    int pollenBlocks;
    Field.FlowerColor color;

    public static abstract class BombBuilder<C extends Bomb, B extends BombBuilder<C, B>>
            extends AbstractBoostAbility.AbstractBoostAbilityBuilder<C, B> {

        public BombBuilder() {
            type(AbilityType.POLLEN);
            duration(5);
        }

    }

}
