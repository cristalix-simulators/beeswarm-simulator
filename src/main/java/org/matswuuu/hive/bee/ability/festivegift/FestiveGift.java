package org.matswuuu.hive.bee.ability.festivegift;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.ability.AbstractBoostAbility;
import org.matswuuu.utils.annotations.JsonCache;

import java.util.Map;

@JsonCache(files = "festiveGift")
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

}
