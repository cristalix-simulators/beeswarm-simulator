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

    transient ProbabilityMap<Rarity> rarityProbabilityMap;
    double giftedChance;
    Set<Rarity> availableRarities;

    public void setChances(Map<Rarity, Double> chances) {
        this.rarityProbabilityMap = new ProbabilityMap<>(chances);
    }

}
