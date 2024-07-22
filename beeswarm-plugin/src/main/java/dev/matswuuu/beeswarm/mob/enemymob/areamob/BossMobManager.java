package dev.matswuuu.beeswarm.mob.enemymob.areamob;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.event.user.mob.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.item.amulet.AmuletService;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMobManager;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BossMobManager implements Listener {

    Set<JsonObject> mobTypes = new HashSet<>();
    BeeSwarmWorldService beeSwarmWorldService;
    EnemyMobManager enemyMobManager;
    AmuletService amuletService;

//    @Override
//    public void initialize() {
//        for (var j : GsonUtility.getGsonArray("mob/enemymob/bossMob.json"))
//            mobTypes.add(j.getAsJsonObject());
//    }

    @EventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof BossMob mob)) return;

        var amulets = mob.getAmulets();
        if (amulets == null) return;
        var amulet = amulets.get();
        if (amulet == null) return;

        var user = event.getGamePlayer();
        amuletService.createAmulet(amulet, user);
    }

//    @Override
//    public Map<UUID, EnemyMob> deserializeMobs() {
//        var mobs = new HashMap<UUID, EnemyMob>();
//        for (var j : mobTypes) {
//            var mob = GlobalSerializers.fromJson(j, BossMob.class);
//            mobs.put(mob.getUuid(), mob);
//        }
//
//        return mobs;
//    }

    public BossMob deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var localizedName = jsonObject.get("localizedName").getAsString();
//        var description = jsonObject.get("description").getAsString();
//        var saveHealth = jsonObject.get("saveHealth").getAsBoolean();
//        var health = jsonObject.get("health").getAsInt();
//        var damage = jsonObject.get("damage").getAsInt();
//        var speed = jsonObject.get("speed").getAsDouble();
//        var width = jsonObject.get("width").getAsFloat();
//        var height = jsonObject.get("height").getAsFloat();
//        var respawnCooldown = jsonObject.get("respawnCooldown").getAsInt();
//        var honeyReward = jsonObject.get("honeyReward").getAsInt();
//        var battlePoints = jsonObject.get("battlePointsReward").getAsInt();
//        var itemReward = enemyMobManager.getItemReward(jsonObject.get("itemReward"));
//        var scale = jsonObject.get("scale").getAsDouble();
//
//        Pair<BeeSwarmWorld, Box> pair = beeSwarmWorldService.getZoneAndWorld(name);
//        var world = pair.getFirst().getWorld();
//        var box = pair.getSecond();
//        var a = box.getA();
//        var b = box.getB();
//        var area = new AxisAlignedBB(world, a.getX(), a.getY(), a.getZ(), b.getX(), b.getY() + 5, b.getZ());
//
//        ProbabilityMap<String> amulets = null;
//        if (jsonObject.has("amulets")) {
//            var amuletsBuilder = new ProbabilityMap.Builder<String>();
//            for (var j : jsonObject.get("amulets").getAsJsonArray()) {
//                var obj = j.getAsJsonObject();
//                var probability = obj.get("probability").getAsInt();
//                var amulet = obj.get("name");
//                var amuletName = amulet.isJsonNull() ? null : amulet.getAsString();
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
