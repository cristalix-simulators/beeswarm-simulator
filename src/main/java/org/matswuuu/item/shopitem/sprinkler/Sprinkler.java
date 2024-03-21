package org.matswuuu.item.shopitem.sprinkler;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Material;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.Badge;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends ShopItem {
    private final static String shop = "sprinkler_shop";

    int count;
    int radius;
    int power;
    int rate;
    Badge badge;
    Material material;

    public Sprinkler(String name, String localizedName, String description, String wordDescription,
                     long price, int[] loc, int count, int radius, int power,
                     int rate, Badge badge, Material material) {
        super(name, localizedName, description, wordDescription, shop, price, loc,
                new HashMap<>(), new EnumMap<>(Stats.class), User.Equipment.SPRINKLER);
        this.count = count;
        this.radius = radius;
        this.power = power;
        this.rate = rate;
        this.badge = badge;
        this.material = material;
    }

    @GsonDeserializer(clazz = Sprinkler.class, files = {"sprinkler"})
    public static class Deserializer implements JsonDeserializer<Sprinkler> {
        @Override
        public Sprinkler deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val price = jsonObject.get("price").getAsLong();

            val count = jsonObject.get("count").getAsInt();
            val radius = jsonObject.get("radius").getAsInt();
            val power = jsonObject.get("power").getAsInt();
            val rate = jsonObject.get("rate").getAsInt();
            val badge = Badge.valueOf(
                    jsonObject.get("badge").getAsString());
            val material = Material.valueOf(
                    jsonObject.get("material").getAsString());

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            return new Sprinkler(name, localizedName, description, wordDescription,
                    price, loc, count, radius, power, rate, badge, material);
        }
    }
}
