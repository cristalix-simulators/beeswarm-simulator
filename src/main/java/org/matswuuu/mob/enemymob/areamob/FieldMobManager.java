package org.matswuuu.mob.enemymob.areamob;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.utils.AxisAlignedBB;
import org.matswuuu.utils.GsonUtility;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class FieldMobManager implements InitializableManager, MobDeserializer {

    Set<JsonObject> mobTypes = new HashSet<>();
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;

    @Override
    public void initialize() {
        for (val j : GsonUtility.getGsonArray("mob/enemymob/fieldMob.json"))
            mobTypes.add(j.getAsJsonObject());
    }

    @Override
    public Map<UUID, EnemyMob> deserializeMobs() {
        val mobs = new HashMap<UUID, EnemyMob>();
        for (val j : mobTypes)
            mobs.putAll(deserialize(j));

        return mobs;
    }

    private Map<UUID, FieldMob> deserialize(JsonElement json) {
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
        val respawnCooldown = jsonObject.get("respawnCooldown").getAsInt();
        val honeyReward = jsonObject.get("honeyReward").getAsInt();
        val battlePoints = jsonObject.get("battlePointsReward").getAsInt();
        val itemReward = enemyMobManager.getItemReward(jsonObject.get("itemReward"));

        val mobs = new HashMap<UUID, FieldMob>();
        for (val e : jsonObject.get("fields").getAsJsonObject().entrySet()) {
            val field = fieldManager.getField(e.getKey());
            val fieldArea = field.getArea();
            val area = new AxisAlignedBB(fieldArea.getFirst().getBlock(), fieldArea.getLast().getBlock());
            val amount = e.getValue().getAsInt();

            for (int i = 0; i < amount; i++) {
                val mob = new FieldMob(name, localizedName, description, health, damage, despawnRadius, speed,
                        width, height, battlePoints, respawnCooldown, honeyReward, itemReward, area);

                mobs.put(mob.getUuid(), mob);
            }
        }

        return mobs;
    }

}
