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
import org.matswuuu.utils.annotations.GsonSerializer;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Jelly extends AbstractItem implements InventoryItem {

    double giftedChance;
    Map<Bee.Rarity, Pair<Integer, Integer>> chances;

    public Jelly(String name, String localizedName, String description, double giftedChance,
                 Map<Bee.Rarity, Pair<Integer, Integer>> chances) {
        super(name, localizedName, description);
        this.giftedChance = giftedChance;
        this.chances = chances;
    }

    @GsonSerializer(clazz = Jelly.class)
    public static class Deserializer implements JsonDeserializer<Jelly> {

        @Override
        public Jelly deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();

            System.out.println(json);

            val giftedChance = jsonObject.get("giftedChance").getAsDouble();
            val chances = new EnumMap<Bee.Rarity, Pair<Integer, Integer>>(Bee.Rarity.class);
            val entryList = new ArrayList<>(jsonObject.get("chances").getAsJsonObject().entrySet());
            entryList.sort(Comparator.comparing(e -> e.getValue().getAsInt()));

            val size = entryList.size();
            for (int i = 0; i < size; i++) {
                val e = entryList.get(i);
                val rarity = Bee.Rarity.valueOf(e.getKey());
                val value = e.getValue().getAsInt();

                Pair<Integer, Integer> pair;
                if (i == 0)
                    pair = new Pair<>(0, value);
                else if (i == size - 1)
                    pair = new Pair<>(entryList.get(i - 1).getValue().getAsInt(), 100);
                else
                    pair = new Pair<>(entryList.get(i - 1).getValue().getAsInt(), value);

                chances.put(rarity, pair);
            }

            return new Jelly(name, localizedName, description, giftedChance, chances);
        }

    }

}
