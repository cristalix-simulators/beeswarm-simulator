package dev.matswuuu.beeswarm.mob.enemymob;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EnemyMobManager implements Listener {


    ObjectMapper objectMapper;
    Map<String, Map.Entry<Class<?>, JsonObject>> jsonEnemyMobs;


    @SneakyThrows
    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var userMobs = event.getGamePlayer().getMobs();
        for (var v : jsonEnemyMobs.values()) {
            var mob = (EnemyMob) objectMapper.readValue(v.getValue().toString(), v.getKey());
            userMobs.put(mob.getUuid(), mob);
        }
    }


// ???????????????????????????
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

//    public EventMob getEventMob(UUID uuid) {
//        return eventMobs.get(uuid);
//    }
//
//    public void addEventMob(EventMob mob) {
//        eventMobs.put(mob.getUuid(), mob);
//    }
//
//    public void removeEventMob(EventMob mob) {
//        eventMobs.remove(mob.getUuid());
//    }
//
//    public void addTargetMob(User user, EnemyMob mob) {
//        user.getTargetMobs().add(mob);
//    }
//
//    public void removeTargetMob(User user, EnemyMob mob) {
//        user.getTargetMobs().remove(mob);
//    }

// todo: move to nms
//    @MessageHandler("bss:mob-attack")
//    private void mobAttackPlayer(Player player, AdvancedModTransfer data) {
//        User user = player.getBungeePlayer();
//        var uuid = data.readUUID();
//        var mob = user.getMobs().getOrDefault(uuid, getEventMob(uuid));
//
//        userRepository.damage(user, mob.getDamage());
//        if (player.getHealth() < 2)
//            new EnemyMobKillUserEvent(user, mob).callEvent();
//        else
//            new EnemyMobAttackUserEvent(user, mob).callEvent();
//    }
//
//
    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<?> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();

        log.debug("{} killed {}", user.getId(), mob.getName());
        ModTransferManager.get().send("bss:remove_mob", user, mob.getUuid());
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        var playerHealth = player.getHealth();
        var damage = event.getFinalDamage();
        if (playerHealth - damage <= 2) {
            event.setCancelled(true);

            var user = UserUtil.getUser(player);
            user.setPollen(0);

            var maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            player.setHealth(maxHealth);
        }
    }

}
