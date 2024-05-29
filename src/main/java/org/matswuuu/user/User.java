package org.matswuuu.user;

import com.google.gson.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.structures.blender.BlenderItem;
import org.matswuuu.user.badge.Badge;
import org.matswuuu.utils.Pair;
import ru.cristalix.core.GlobalSerializers;

import java.lang.reflect.Type;
import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public final class User {

    Map<Equipment, AbstractItem> equipment = new EnumMap<>(Equipment.class);
    Map<Integer, Bee> bees = new HashMap<>();
    Map<String, Amulet> amulets = new HashMap<>();
    Map<AbstractItem, Integer> items = new HashMap<>();
    Map<String, Long> cooldowns = new HashMap<>();
    Map<UUID, EnemyMob> mobs = new HashMap<>();
    Map<String, Pair<Integer, Quest>> quests = new LinkedHashMap<>();
    Map<String, Badge> badges = new LinkedHashMap<>();
    Set<String> subscriptions = new HashSet<>();
    UUID uuid;

    Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    List<EnemyMob> targetMobs = new ArrayList<>();

    @NonFinal
    double pollen;
    @NonFinal
    double honey;
    @NonFinal
    int battlePoints;
    @NonFinal
    long secondsPlayed;
    @NonFinal
    BlenderItem blenderItem;

    @NonFinal
    double capacity;
    @NonFinal
    boolean converting;

    public User(UUID uuid) {
        this.uuid = uuid;

        for (val value : Stats.VALUES)
            stats.put(value, value.getDefaultValue());
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public static class Serializer implements JsonSerializer<User> {

        public JsonElement serialize(User user, Type type,
                                     JsonSerializationContext context) {
            val jsonObject = new JsonObject();

            jsonObject.addProperty("pollen", user.getPollen());
            jsonObject.addProperty("honey", user.getHoney());
            jsonObject.addProperty("battlePoints", user.getBattlePoints());
            jsonObject.addProperty("secondsPlayed", user.getSecondsPlayed());
            jsonObject.addProperty("subscriptions", GlobalSerializers.toJson(user.getSubscriptions()));
            jsonObject.add("badges", context.serialize(user.getBadges(), JsonArray.class));

            return jsonObject;
        }

    }

    public static class Deserializer implements JsonDeserializer<User> {

        public User deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = new JsonObject();

            val uuid = UUID.fromString(jsonObject.get("id").getAsString());

            return new User(uuid);
        }
    }

}
