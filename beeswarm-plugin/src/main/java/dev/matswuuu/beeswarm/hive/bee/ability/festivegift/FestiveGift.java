package dev.matswuuu.beeswarm.hive.bee.ability.festivegift;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

//@JsonCache(files = "festiveGift")
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FestiveGift extends AbstractBoostAbility {

    int players;
    Map<String, Integer> items;

    public FestiveGift(String name, String localizedName, String description,
                       int players, Map<String, Integer> items) {
        super(name, localizedName, description, AbilityType.POLLEN, 0, 1, Map.of());
        this.players = players;
        this.items = items;
    }

    @Override
    public String getEffectId() {
        return name;
    }

}
