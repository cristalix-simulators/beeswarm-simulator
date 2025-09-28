package dev.matswuuu.beeswarm.data.item.jelly;

import dev.matswuuu.beeswarm.data.entity.bee.BeeRarity;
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

    transient ProbabilityMap<BeeRarity> rarityProbabilityMap;
    double giftedChance;
    Set<BeeRarity> availableRarities;

    public void setChances(Map<BeeRarity, Double> chances) {
        this.rarityProbabilityMap = new ProbabilityMap<>(chances);
    }

}
