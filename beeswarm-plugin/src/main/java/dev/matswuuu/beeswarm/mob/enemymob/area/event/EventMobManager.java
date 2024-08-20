package dev.matswuuu.beeswarm.mob.enemymob.area.event;

import dev.matswuuu.beeswarm.event.user.mob.UserAttackEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMobManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EventMobManager implements Listener {

    GamePlayerService gamePlayerService;

    @GenericEventHandler
    public void onEnemyMobSpawn(EnemyMobSpawnEvent<EventMob> event) {
        var mob = event.getMob();
        mob.createEntity(event.getLocation());
    }

    @GenericEventHandler
    public void onEventModDefeated(EventMobDefeatedEvent event) {
        var mob = event.getMob();
        mob.getEntity().die();
    }

    @GenericEventHandler
    public void onUserAttackEnemyMobEvent(UserAttackEnemyMobEvent<EventMob> event) {
        var uuid = event.getGamePlayer().getId();
        event.getMob().addAttackerDamage(uuid, event.getDamage());
    }

    public int countMobHealth(Field field, int health) {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var bees = user.getBees();
            var total = bees.stream()
                    .filter(Objects::nonNull)
                    .mapToInt(Bee::getLevel)
                    .sum();
            health += total * bees.size();
        }

        return health * field.getBeesRequired() / 10;
    }

}
