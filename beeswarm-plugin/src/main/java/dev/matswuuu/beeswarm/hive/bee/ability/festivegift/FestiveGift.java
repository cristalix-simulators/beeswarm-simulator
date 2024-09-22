package dev.matswuuu.beeswarm.hive.bee.ability.festivegift;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FestiveGift extends AbstractAbility {

    int players;
    Map<String, Integer> items;

    public static abstract class FestiveGiftBuilder<C extends FestiveGift, B extends FestiveGiftBuilder<C, B>>
            extends AbstractAbility.AbstractAbilityBuilder<C, B> {

        public FestiveGiftBuilder() {
            type(AbilityType.POLLEN);
            duration(0);
        }

    }

}
