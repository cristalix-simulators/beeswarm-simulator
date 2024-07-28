package dev.matswuuu.beeswarm.hive.bee.ability.festivegift;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FestiveGift extends AbstractAbility {

    int players;
    Map<String, Integer> items;

    public FestiveGift(String name, String localizedName, String description,
                       int players, Map<String, Integer> items) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
        this.players = players;
        this.items = items;
    }

}
