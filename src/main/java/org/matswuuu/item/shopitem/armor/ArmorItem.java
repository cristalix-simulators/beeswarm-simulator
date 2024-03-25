package org.matswuuu.item.shopitem.armor;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;


@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ArmorItem extends ShopItem {
    long capacity;

    public ArmorItem(String name, String localizedName, String description, String wordDescription,
                     String shop, long price, long capacity, User.Equipment part, Map<String, Integer> shopCost,
                     Map<Stats, Double> stats) {
        super(name, localizedName, description, wordDescription, shop, price, shopCost, stats, part);
        this.capacity = capacity;
    }

    @GsonDeserializer(clazz = ArmorItem.class, files = {"hat", "bag", "belt", "boots"})
    public static class Deserializer implements JsonDeserializer<ArmorItem> {
        @Override
        public ArmorItem deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val shop = jsonObject.get("shop").getAsString();
            val price = jsonObject.get("price").getAsInt();

            val part = User.Equipment.valueOf(
                    jsonObject.get("part").getAsString());
            val capacity = jsonObject.get("capacity").getAsInt();
            val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));
            val cost = GsonUtility.getItemMap(jsonObject.get("cost"));

            return new ArmorItem(name, localizedName, description, wordDescription,
                    shop, price, capacity, part, cost, buffs);
        }
    }
}
