package dev.matswuuu.beeswarm.mob.enemymob.area.event;

import dev.matswuuu.beeswarm.event.mob.EventMobDieEvent;
import dev.matswuuu.beeswarm.event.mob.EventMobSpawnEvent;
import dev.matswuuu.beeswarm.event.user.mob.UserAttackEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EventMobManager implements Listener {

    GamePlayerService gamePlayerService;

    @GenericEventHandler
    public void spawnMob(EventMobSpawnEvent<?> event) {
        I18n.broadcastI18NMessage(event.getSpawnMessage());

        var mob = event.getMob();
        var entity = mob.createEntity(event.getSpawnLocation());
        ModTransferManager.get().sendAll("bss:add-health-bar", entity.id, mob.getScale());
    }

    private void removeMob(EventMob mob) {
        mob.getEntity().die();
        ModTransferManager.get().sendAll("bss:remove-health-bar", mob.getUuid());
    }

    @GenericEventHandler
    public void onEventMobDie(EventMobDieEvent<?> event) {
        I18n.broadcastI18NMessage(event.getDieMessage());
        removeMob(event.getMob());
    }

    @GenericEventHandler
    public void onEventModDefeated(EventMobDefeatedEvent event) {
        removeMob(event.getMob());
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

        var beesRequired = field.getBeesRequired();
        return beesRequired == 0 ? health : health * beesRequired / 10;
    }

}
