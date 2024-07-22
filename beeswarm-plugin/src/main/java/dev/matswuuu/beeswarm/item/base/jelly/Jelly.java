package dev.matswuuu.beeswarm.item.base.jelly;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.utils.Pair;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Jelly extends AbstractItem implements InventoryItem {

    Map<Bee.Rarity, Pair<Integer, Integer>> chances = new HashMap<>();
    double giftedChance;

    public Jelly(String name, String localizedName, String description, double giftedChance, Map<String, Integer> chances) {
        super(name, localizedName, description);
        this.giftedChance = giftedChance;

        var entryList = new ArrayList<>(chances.entrySet());
        entryList.sort(Map.Entry.comparingByValue());
        var size = entryList.size();
        for (int i = 0; i < size; i++) {
            var e = entryList.get(i);
            var rarity = Bee.Rarity.valueOf(e.getKey());
            var value = e.getValue();

            Pair<Integer, Integer> pair;
            if (i == 0)
                pair = new Pair<>(0, value);
            else if (i == size - 1)
                pair = new Pair<>(entryList.get(i - 1).getValue(), 100);
            else
                pair = new Pair<>(entryList.get(i - 1).getValue(), value);

            this.chances.put(rarity, pair);
        }
    }

}
