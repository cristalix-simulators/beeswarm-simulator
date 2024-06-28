package org.matswuuu.mob.enemymob.areamob;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.amulet.AmuletManager;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.utils.AxisAlignedBB;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.ProbabilityMap;
import org.matswuuu.world.BeeSwarmWorld;
import org.matswuuu.world.BeeSwarmWorldService;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.build.models.Box;

import java.lang.reflect.Type;
import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class BossMobManager implements InitializableManager, MobDeserializer, JsonDeserializer<BossMob> {

    Set<JsonObject> mobTypes = new HashSet<>();
    BeeSwarmWorldService beeSwarmWorldService;
    EnemyMobManager enemyMobManager;
    AmuletManager amuletManager;

    @Override
    public void initialize() {
        for (val j : GsonUtility.getGsonArray("mob/enemymob/bossMob.json"))
            mobTypes.add(j.getAsJsonObject());
    }

    @EventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof BossMob mob)) return;

        val amulets = mob.getAmulets();
        if (amulets == null) return;
        val amulet = amulets.get();
        if (amulet == null) return;

        val user = event.getUser();
        amuletManager.createAmulet(amulet, user);
    }

    @Override
    public Map<UUID, EnemyMob> deserializeMobs() {
        val mobs = new HashMap<UUID, EnemyMob>();
        for (val j : mobTypes) {
            val mob = GlobalSerializers.fromJson(j, BossMob.class);
            mobs.put(mob.getUuid(), mob);
        }

        return mobs;
    }

    @Override
    public BossMob deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
//        val jsonObject = json.getAsJsonObject();
//
//        val name = jsonObject.get("name").getAsString();
//        val localizedName = jsonObject.get("localizedName").getAsString();
//        val description = jsonObject.get("description").getAsString();
//        val saveHealth = jsonObject.get("saveHealth").getAsBoolean();
//        val health = jsonObject.get("health").getAsInt();
//        val damage = jsonObject.get("damage").getAsInt();
//        val speed = jsonObject.get("speed").getAsDouble();
//        val width = jsonObject.get("width").getAsFloat();
//        val height = jsonObject.get("height").getAsFloat();
//        val respawnCooldown = jsonObject.get("respawnCooldown").getAsInt();
//        val honeyReward = jsonObject.get("honeyReward").getAsInt();
//        val battlePoints = jsonObject.get("battlePointsReward").getAsInt();
//        val itemReward = enemyMobManager.getItemReward(jsonObject.get("itemReward"));
//        val scale = jsonObject.get("scale").getAsDouble();
//
//        Pair<BeeSwarmWorld, Box> pair = beeSwarmWorldService.getZoneAndWorld(name);
//        val world = pair.getFirst().getWorld();
//        val box = pair.getSecond();
//        val a = box.getA();
//        val b = box.getB();
//        val area = new AxisAlignedBB(world, a.getX(), a.getY(), a.getZ(), b.getX(), b.getY() + 5, b.getZ());
//
//        ProbabilityMap<String> amulets = null;
//        if (jsonObject.has("amulets")) {
//            val amuletsBuilder = new ProbabilityMap.Builder<String>();
//            for (val j : jsonObject.get("amulets").getAsJsonArray()) {
//                val obj = j.getAsJsonObject();
//                val probability = obj.get("probability").getAsInt();
//                val amulet = obj.get("name");
//                val amuletName = amulet.isJsonNull() ? null : amulet.getAsString();
//
//                amuletsBuilder.put(probability, amuletName);
//            }
//
//            amulets = amuletsBuilder.build();
//        }
//
//        return new BossMob(name, localizedName, description, health, damage, speed,
//                width, height, battlePoints, respawnCooldown, honeyReward, itemReward,
//                saveHealth, area, amulets, scale);

        return null;
    }

}
