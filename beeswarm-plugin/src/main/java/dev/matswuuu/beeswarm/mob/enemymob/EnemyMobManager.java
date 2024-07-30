package dev.matswuuu.beeswarm.mob.enemymob;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobAttackUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobKillUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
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
import java.util.UUID;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EnemyMobManager implements Listener {

    UserRepository userRepository;
    ObjectMapper objectMapper;
    Map<String, Map.Entry<Class<?>, JsonObject>> jsonEnemyMobs;

    @SneakyThrows
    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var userMobs = event.getGamePlayer().getMobs();
        for (var v : jsonEnemyMobs.values()) 
            userMobs.add((EnemyMob) objectMapper.readValue(v.getValue().toString(), v.getKey()));
    }

    @GenericEventHandler
    public void onEnemyMobDie(EnemyMobDieEvent<?> event) {
        event.getGamePlayer().getTargetMobs().remove(event.getMob());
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

// todo: move to nms
    @MessageHandler("bss:mob-attack")
    public void mobAttackPlayer(@Sender User user, UUID uuid) {
        user.getMobs().stream()
                .filter(m -> m.getUuid().equals(uuid))
                .findFirst()
                .ifPresent(mob -> {
                    userRepository.damage(user, mob.getDamage());
                    if (user.getPlayer().getHealth() < 2)
                        new EnemyMobKillUserEvent<>(user, mob).callEvent();
                    else
                        new EnemyMobAttackUserEvent<>(user, mob).callEvent();
                });
    }

    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<?> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();

        var mobName = mob.getName();
        var battlePoints = mob.getBattlePoints();
        user.setBattlePoints(user.getBattlePoints() + battlePoints);

        if (mobName.contains("%"))
            mobName = mobName.substring(0, mobName.length() - 2);

        new UserCompleteTaskEvent(user, QuestRequirement.ADD_BATTLEPOINT, battlePoints).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.KILL_MOB, mobName, 1L).callEvent();

        log.debug("{} killed {}", user.getId(), mob.getName());
        ModTransferManager.get().send("bss:remove_mob", user, mob.getUuid());
    }

}
