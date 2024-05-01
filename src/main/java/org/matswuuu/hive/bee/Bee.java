package org.matswuuu.hive.bee;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.abilities.AbstractAbility;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class  Bee {
    final UUID uuid = UUID.randomUUID();
    final String name;
    final String localizedName;
    final Color color;
    final Rarity rarity;
    final Map<String, AbstractAbility> abilities;
    final Map<Stats, Double> giftedBonus;

    int gatherAmount;
    int productionAmount;
    int damage;
    int level = 1;
    long bond = 0L;
    boolean gifted = false;

    long lastToken = 0;

    public Bee(String name, String localizedName, Color color, Rarity rarity, Map<String, AbstractAbility> abilities,
               Map<Stats, Double> giftedBonus, int gatherAmount, int productionAmount, int damage) {
        this.name = name;
        this.localizedName = localizedName;
        this.color = color;
        this.rarity = rarity;
        this.abilities = abilities;
        this.giftedBonus = giftedBonus;
        this.gatherAmount = gatherAmount;
        this.productionAmount = productionAmount;
        this.damage = damage;
    }

    public void update() {
        gatherAmount = (int) (gatherAmount + gatherAmount * 0.1);
        productionAmount = (int) (productionAmount + productionAmount * 0.1);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    public enum Rarity {
        COMMON("beeswarm.bee.rarity.common.localizedname"),
        RARE("beeswarm.bee.rarity.rare.localizedname"),
        EPIC("beeswarm.bee.rarity.epic.localizedname"),
        LEGENDARY("beeswarm.bee.rarity.legendary.localizedname"),
        EVENT("beeswarm.bee.rarity.event.localizedname");

        public static final Rarity[] VALUES = values();

        String name;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum Color {
        COLORLESS("sunflower_seed", "pineapple"),
        BLUE("blueberry"),
        RED("strawberry");

        public static final Color[] VALUES = values();

        List<String> favoriteTreats;

        Color(String... favoriteTreats) {
            this.favoriteTreats = List.of(favoriteTreats);
        }
    }

    @GsonDeserializer(clazz = Bee.class, files = {"beeType"})
    public static class Deserializer implements JsonDeserializer<Bee> {

        @Override
        public Bee deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val color = Color.valueOf(
                    jsonObject.get("color").getAsString());
            val rarity = Rarity.valueOf(
                    jsonObject.get("rarity").getAsString());
            val gatherAmount = jsonObject.get("gatherAmount").getAsInt();
            val productionAmount = jsonObject.get("productionAmount").getAsInt();
            val damage = jsonObject.get("damage").getAsInt();
            val giftedBonus = GsonUtility.getBuffsMap(jsonObject.get("giftedBonus"));

            val abilities = new HashMap<String, AbstractAbility>();
            if (jsonObject.has("abilities")) {
                val jsonCache = GsonUtility.getJsonCache();
                for (val j : jsonObject.get("abilities").getAsJsonArray()) {
                    val pair = jsonCache.get(j.getAsString());
                    val ability = (AbstractAbility) GsonUtility.getGson(pair.getFirst(), pair.getSecond());

                    abilities.put(ability.getName(), ability);
                }
            }

            return new Bee(name, localizedName, color, rarity, abilities, giftedBonus,
                    gatherAmount, productionAmount, damage);
        }

    }

}
