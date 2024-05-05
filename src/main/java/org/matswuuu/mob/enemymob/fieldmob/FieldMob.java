package org.matswuuu.mob.enemymob.fieldmob;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class FieldMob extends EnemyMob {

    boolean saveHealth;
    int respawnCooldown;
    int honeyReward;
    int battlePointsReward;
    Map<String, Integer> itemReward;

    @NonFinal
    Collection<Location> spawnArea;

    public FieldMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, boolean saveHealth, int respawnCooldown, int honeyReward,
                    int battlePointsReward, Map<String, Integer> itemReward) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height);
        this.saveHealth = saveHealth;
        this.respawnCooldown = respawnCooldown;
        this.honeyReward = honeyReward;
        this.battlePointsReward = battlePointsReward;
        this.itemReward = itemReward;
    }

    public FieldMob(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
                    double speed, float width, float height, boolean saveHealth, int respawnCooldown, int honeyReward,
                    int battlePointsReward, Map<String, Integer> itemReward, Collection<Location> spawnArea) {
        this(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height, saveHealth,
                respawnCooldown, honeyReward, battlePointsReward, itemReward);
        this.spawnArea = spawnArea;
    }

    public void restore() {
        timeCreated = 0;
        alive = false;
        if (!saveHealth)
            health = maxHealth;
    }

    @GsonDeserializer(clazz = FieldMob.class, files = {"fieldMob"})
    public static class Deserializer implements JsonDeserializer<FieldMob> {

        @Override
        public FieldMob deserialize(JsonElement json, Type type,
                                    JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val health = jsonObject.get("health").getAsInt();
            val damage = jsonObject.get("damage").getAsInt();
            val despawnRadius = jsonObject.get("despawnRadius").getAsInt();
            val speed = jsonObject.get("speed").getAsDouble();
            val width = jsonObject.get("width").getAsFloat();
            val height = jsonObject.get("height").getAsFloat();
            val saveHealth = jsonObject.get("saveHealth").getAsBoolean();
            val respawnCooldown = jsonObject.get("respawnCooldown").getAsInt();
            val honeyReward = jsonObject.get("honeyReward").getAsInt();
            val battlePointsReward = jsonObject.get("battlePointsReward").getAsInt();
            Map<String, Integer> itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));

            if (jsonObject.has("world")) {
                val world = Bukkit.getWorld(
                        jsonObject.get("world").getAsString());
                int[] pos1 = context.deserialize(jsonObject.get("pos1"), int[].class);
                int[] pos2 = context.deserialize(jsonObject.get("pos2"), int[].class);

                val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
                val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);
                val spawnArea = Utils.getVolume(loc1, loc2);

                return new FieldMob(name, localizedName, description, health, damage, despawnRadius, speed,
                        width, height, saveHealth, respawnCooldown, honeyReward, battlePointsReward, itemReward, spawnArea);
            }

            return new FieldMob(name, localizedName, description, health, damage, despawnRadius, speed,
                    width, height, saveHealth, respawnCooldown, honeyReward, battlePointsReward, itemReward);
        }

    }

}
