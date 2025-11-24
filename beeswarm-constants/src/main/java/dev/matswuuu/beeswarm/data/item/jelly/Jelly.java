package dev.matswuuu.beeswarm.data.item.jelly;

import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.util.probability.ProbabilityMap;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Jelly extends InventoryItem {

    double giftedChance;
    Map<Rarity, Double> chances;
    Set<Rarity> availableRarities;

    public NavigableMap<Rarity, Double> getChances() {
        val tree = new TreeMap<Rarity, Double>(Comparator.comparingDouble(chances::get));
        tree.putAll(chances);
        return tree;
    }

}
