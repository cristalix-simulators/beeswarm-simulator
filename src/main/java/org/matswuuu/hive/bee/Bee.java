package org.matswuuu.hive.bee;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.matswuuu.hive.bee.abilities.AbstractAbility;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.Type;
import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class Bee {
    final TreeMap<Long, Integer> LEVEL_BOND = new TreeMap<>() {{
        put(0L, 1);
        put(10L, 2);
        put(50L, 3);
        put(250L, 4);
        put(1_000L, 5);
        put(5_000L, 6);
        put(20_000L, 7);
        put(80_000L, 8);
        put(350_000L, 9);
        put(800_000L, 10);
    }};

    final String name;
    final String localizedName;
    final Color color;
    final Rarity rarity;
    final Set<AbstractAbility> abilities;
    final Map<Stats, Double> giftedBonus;

    int gatherAmount;
    int productionAmount;
    int damage;
    UUID uuid;

    int level = 1;
    long bond = 0L;
    boolean gifted = false;

    long lastToken = 0;

    public Bee(String name, String localizedName, Color color, Rarity rarity, Set<AbstractAbility> abilities,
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

    public void feed(Treat treat, int amount) {
        val favoriteTreats = color.getFavoriteTreats();

        long bond = favoriteTreats.contains(treat.getName()) ? 50 : treat.getBond();
        increaseBond(bond * amount);
    }

    public void increaseBond(long b) {
        bond += b;

        val entry = LEVEL_BOND.floorEntry(bond);

        if (entry.getKey() <= bond) {
            gatherAmount = gatherAmount - gatherAmount * level;
            productionAmount = productionAmount - productionAmount * level;

            gatherAmount = (int) (gatherAmount + gatherAmount * 0.1);
            productionAmount =(int) (productionAmount + productionAmount * 0.1);
            level = entry.getValue();
        }
    }

    public long produce(Player player) {
        User user = player.getBungeePlayer();
        val stats = user.getStats();

        return (long) (productionAmount *
                stats.get(Stats.CONVERT_RATE) *
                stats.get(Stats.HONEY_PER_POLLEN));
    }

    public void createPollenToken(Player player) {
        val pollenAbilities = abilities.stream()
                .filter(a -> a.getType() == AbstractAbility.AbilityType.POLLEN)
                .toList();
        if (pollenAbilities.isEmpty()) return;

        val random = new Random();
        val ability = pollenAbilities.get(random.nextInt(pollenAbilities.size()));

        val uuid = UUID.randomUUID();
        new ModTransfer()
                .writeItem(ability.getTexture())
                .writeUUID(uuid)
                .writeUUID(uuid)
                .send("bss:create_bee_token", player);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    public enum Rarity {
        COMMON("beeswarm.bee.rarity.common.localizedname"),
        RARE("beeswarm.bee.rarity.rare.localizedname"),
        EPIC("beeswarm.bee.rarity.epic.localizedname"),
        LEGENDARY("beeswarm.bee.rarity.legendary.localizedname");

        String name;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    public enum Color {
        COLORLESS(List.of("sunflower_seed", "pineapple")),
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
            val giftedBonus = GsonUtility.getBuffsMap(jsonObject.get("giftedBonus"));

            val abilities = new HashSet<AbstractAbility>();
            val jsonCache = GsonUtility.getJsonCache();
            for (val j : jsonObject.get("abilities").getAsJsonArray()) {
                val pair = jsonCache.get(j.getAsString());
                val ability = (AbstractAbility) GsonUtility.getGson(pair.getFirst(), pair.getSecond());

                abilities.add(ability);
            }

            return new Bee(name, localizedName, color, rarity, abilities, giftedBonus,
                    gatherAmount, productionAmount, damage);
        }
    }
}
