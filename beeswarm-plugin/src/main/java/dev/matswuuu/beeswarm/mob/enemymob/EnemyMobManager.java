package dev.matswuuu.beeswarm.mob.enemymob;

import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.event.user.mob.EnemyMobAttackUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.EnemyMobKillUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.MobDeserializer;
import dev.matswuuu.beeswarm.mob.enemymob.areamob.event.EventMob;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.ProbabilityMap;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
@Slf4j
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EnemyMobManager implements Listener, MessageListener {

    Map<UUID, EventMob> eventMobs = new HashMap<>();
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    UserDataService userDataService;
    ItemService itemService;
    FieldService fieldService;

    @NonFinal
    Set<MobDeserializer> mobDeserializers;

//    @Override
//    public void initialize() {
//        mobDeserializers = guiceInjector.getInstances(MobDeserializer.class);
//    }
//
//    public String getMobLocalizedName(String name) {
//        for (var pair : gsonManager.getJsonCache().entrySet()) {
//            var key = pair.getKey();
//            key = key.substring(0, key.length() - 2);
//
//            if (key.equals(name)) {
//                var jsonObject = pair.getValue().getFirst();
//                return jsonObject.get("localizedName").getAsString();
//            }
//        }
//
//        return null;
//    }

    public EventMob getEventMob(UUID uuid) {
        return eventMobs.get(uuid);
    }

    public void addEventMob(EventMob mob) {
        eventMobs.put(mob.getUuid(), mob);
    }

    public void removeEventMob(EventMob mob) {
        eventMobs.remove(mob.getUuid());
    }

    public void addTargetMob(User user, EnemyMob mob) {
        user.getTargetMobs().add(mob);
    }

    public void removeTargetMob(User user, EnemyMob mob) {
        user.getTargetMobs().remove(mob);
    }

    @MessageHandler(channel = "bss:rem_target_mob")
    private void removeTargetMob(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var mobUuid = data.readUUID();
        var mob = user.getMobs().get(mobUuid);

        removeTargetMob(user, mob);
    }

    @MessageHandler(channel = "bss:mobattack_player")
    private void mobAttackPlayer(Player player, AdvancedModTransfer data) {
        User user = player.getBungeePlayer();
        var uuid = data.readUUID();
        var mob = user.getMobs().getOrDefault(uuid, getEventMob(uuid));

        userRepository.damage(user, mob.getDamage());
        if (player.getHealth() < 2)
            new EnemyMobKillUserEvent(user, mob).callEvent();
        else
            new EnemyMobAttackUserEvent(user, mob).callEvent();
    }

    public Map<UUID, EnemyMob> createMobs() {
        var mobs = new HashMap<UUID, EnemyMob>();

        for (var deserializer : mobDeserializers)
            mobs.putAll(deserializer.deserializeMobs());

        return mobs;
    }

    @EventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();

        log.info("{}({}) killed {}",
                user.getPlayer().getName(), user.getId(), mob.getName());

        new AdvancedModTransfer()
                .writeUUID(mob.getUuid())
                .send("bss:remove_mob", user);
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        var playerHealth = player.getHealth();
        var damage = event.getFinalDamage();
        if (playerHealth - damage <= 2) {
            event.setCancelled(true);

            User user = player.getBungeePlayer();
            user.setPollen(0);


//            beeSwarmWorldService.teleportToSpawn(player, beeSwarmWorldService.getBeeSwarmWorld("start"));

            var maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            player.setHealth(maxHealth);
        }
    }

    public ProbabilityMap<EnemyMob.ItemReward> getItemReward(JsonElement json) {
        var itemRewardBuilder = new ProbabilityMap.Builder<EnemyMob.ItemReward>();

        for (var e : json.getAsJsonObject().entrySet()) {
            var itemName = e.getKey();
            var obj = e.getValue().getAsJsonObject();
            var min = obj.get("min").getAsInt();
            var max = obj.get("max").getAsInt();
            var probability = obj.get("probability").getAsInt();

            itemRewardBuilder.put(probability, new EnemyMob.ItemReward(itemName, min, max));
        }

        return itemRewardBuilder.build();
    }

//    @Override
//    public JsonObject serialize(EnemyMob mob, Type type,
//                                JsonSerializationContext context) {
//        var jsonObject = new JsonObject();
//
//        jsonObject.addProperty("name", mob.getName());
//        jsonObject.addProperty("timeCreated", mob.getTimeCreated());
//        if (mob.isSaveHealth()) jsonObject.addProperty("health", mob.getHealth());
//
//        return jsonObject;
//    }
//
//    @Override
//    public EnemyMob deserialize(JsonElement json, Type type,
//                                JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var pair = gsonManager.getCacheJson(name);
//        var mob = (EnemyMob) GlobalSerializers.fromJson(pair.getFirst(), pair.getSecond());
//
//        mob.setTimeCreated(jsonObject.get("timeCreated").getAsLong());
//        if (jsonObject.has("health")) mob.setHealth(jsonObject.get("health").getAsInt());
//
//        return mob;
//    }

}
