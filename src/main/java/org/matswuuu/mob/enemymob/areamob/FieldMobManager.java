package org.matswuuu.mob.enemymob.areamob;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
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
import ru.cristalix.core.GlobalSerializers;

import java.lang.reflect.Type;
import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class FieldMobManager implements InitializableManager, MobDeserializer, JsonDeserializer<FieldMob> {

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
        for (val j : mobTypes) {
            val mob = GlobalSerializers.fromJson(j, FieldMob.class);
            mobs.put(mob.getUuid(), mob);
        }

        return mobs;
    }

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
        val respawnCooldown = jsonObject.get("respawnCooldown").getAsInt();
        val honeyReward = jsonObject.get("honeyReward").getAsInt();
        val battlePoints = jsonObject.get("battlePointsReward").getAsInt();
        val itemReward = enemyMobManager.getItemReward(jsonObject.get("itemReward"));
        val field = fieldManager.getField(jsonObject.get("field").getAsString());
        val area = field.getAabb();

        return new FieldMob(name, localizedName, description, health, damage, despawnRadius, speed,
                width, height, battlePoints, respawnCooldown, honeyReward, itemReward, area);
    }

}
