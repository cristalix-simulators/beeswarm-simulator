package dev.matswuuu.beeswarm.item.base.jelly;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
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
public class Jelly extends AbstractItem implements InventoryItem {

    ProbabilityMap<Bee.Rarity> rarityProbabilityMap;
    double giftedChance;

    @Override
    public InventoryItem.Category getCategory() {
        return InventoryItem.Category.EGG;
    }

    public static abstract class JellyBuilder<C extends Jelly, B extends JellyBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B chances(Map<Bee.Rarity, Double> chances) {
            this.rarityProbabilityMap = new ProbabilityMap<>(chances);
            return self();
        }

    }

}
