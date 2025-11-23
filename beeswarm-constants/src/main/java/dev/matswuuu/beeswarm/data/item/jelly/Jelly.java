package dev.matswuuu.beeswarm.data.item.jelly;

import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.util.probability.ProbabilityMap;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Jelly extends InventoryItem {

    double giftedChance;
    Map<Rarity, Double> chances;
    Set<Rarity> availableRarities;

}
