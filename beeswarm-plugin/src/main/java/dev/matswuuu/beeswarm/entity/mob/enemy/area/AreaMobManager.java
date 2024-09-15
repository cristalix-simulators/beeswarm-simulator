package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AreaMobManager {

    EnemyMobManager enemyMobManager;

    @GenericEventHandler
    public void onEnemyMobSpawn(EnemyMobSpawnEvent<AreaMob> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();
        var player = user.getPlayer();
        var entity = mob.createEntity(event.getLocation());

        entity.setTarget(player);
        enemyMobManager.removeEntity(player, mob);
        user.getTargetMobs().add(mob);
        ModTransferManager.get().send(ModTransferChannel.MOB_AREA_CREATE, user, mob);
    }

    @GenericEventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var user = UserUtil.getUser(event.getPlayer());
        for (var mob : new ArrayList<>(user.getTargetMobs()))
            if (mob instanceof AreaMob) new EnemyMobDieEvent<>(user, mob).callEvent();
    }

    @GenericEventHandler
    public void onEnemyMobDie(EnemyMobDieEvent<AreaMob> event) {
        event.getMob().restore();
    }

    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<AreaMob> event) {
        event.getMob().setAlive(false);
    }

}
