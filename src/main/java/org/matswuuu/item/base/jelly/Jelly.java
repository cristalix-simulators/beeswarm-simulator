package org.matswuuu.item.base.jelly;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.ProbabilityMap;
import org.matswuuu.utils.annotations.GsonSerializer;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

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
