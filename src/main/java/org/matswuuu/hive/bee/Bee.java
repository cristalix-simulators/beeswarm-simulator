package org.matswuuu.hive.bee;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public final class Bee {
    final String name;
    final String localizedName;
    final Color color;
    final Rarity rarity;
    final Set<Ability> abilities;
    final Map<Stats, Double> giftedBonus;
    @NonNull
    Integer gatherAmount;
    @NonNull
    Integer productionAmount;
    @NonNull
    Integer damage;
    UUID uuid;

    int level = 1;
    long bond = 0L;
    boolean gifted = false;

    long lastToken = 0;

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    public enum Rarity {
        COMMON("Обычная"),
        RARE("Редкая"),
        EPIC("Эпическая"),
        LEGENDARY("Легендарная");

        String name;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    public enum Color {
        COLORLESS(List.of("sunflower", "pineapple")),
        BLUE(List.of("blueberry")),
        RED(List.of("strawberry"));

        List<String> favoriteTreats;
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
            Map<Stats, Double> giftedBonus = GsonUtility.getGson(jsonObject.get("giftedBonus"),
                    new TypeToken<EnumMap<Stats, Double>>(){}.getType());

            val abilities = new HashSet<Ability>();
            if (jsonObject.has("abilities")) {
                val array = jsonObject.get("abilities").getAsJsonArray();

                for (val v : array) {
                    val abilityName = v.getAsJsonObject().get("name").getAsString();
                    Ability ability = GsonUtility.getGson(v, abilityName);
                    abilities.add(ability);
                }
            }

            return new Bee(name, localizedName, color, rarity, abilities, giftedBonus, gatherAmount,
                    productionAmount, damage);
        }
    }
}
