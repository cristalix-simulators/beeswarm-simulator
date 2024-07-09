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
import org.matswuuu.field.FieldService;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.GlobalSerializers;

import java.lang.reflect.Type;
import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class FieldMobManager implements InitializableManager, MobDeserializer, JsonDeserializer<FieldMob> {

    Set<JsonObject> mobTypes = new HashSet<>();
    FieldService fieldService;
    EnemyMobManager enemyMobManager;

    @Override
    public void initialize() {
        for (var j : GsonUtility.getGsonArray("mob/enemymob/fieldMob.json"))
            mobTypes.add(j.getAsJsonObject());
    }

    @Override
    public Map<UUID, EnemyMob> deserializeMobs() {
        var mobs = new HashMap<UUID, EnemyMob>();
        for (var j : mobTypes) {
            var mob = GlobalSerializers.fromJson(j, FieldMob.class);
            mobs.put(mob.getUuid(), mob);
        }

        return mobs;
    }

    @Override
    public FieldMob deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var localizedName = jsonObject.get("localizedName").getAsString();
//        var description = jsonObject.get("description").getAsString();
//        var health = jsonObject.get("health").getAsInt();
//        var damage = jsonObject.get("damage").getAsInt();
//        var speed = jsonObject.get("speed").getAsDouble();
//        var width = jsonObject.get("width").getAsFloat();
//        var height = jsonObject.get("height").getAsFloat();
//        var respawnCooldown = jsonObject.get("respawnCooldown").getAsInt();
//        var honeyReward = jsonObject.get("honeyReward").getAsInt();
//        var battlePoints = jsonObject.get("battlePointsReward").getAsInt();
//        var itemReward = enemyMobManager.getItemReward(jsonObject.get("itemReward"));
//        var field = fieldService.getField(jsonObject.get("field").getAsString());
//        var area = field.getAabb();
//
//        return new FieldMob(name, localizedName, description, health, damage, speed,
//                width, height, battlePoints, respawnCooldown, honeyReward, itemReward, area);

        return null;
    }

}
