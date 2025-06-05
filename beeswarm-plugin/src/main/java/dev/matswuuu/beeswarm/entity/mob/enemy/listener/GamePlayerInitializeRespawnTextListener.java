package dev.matswuuu.beeswarm.entity.mob.enemy.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.entity.mob.EnemyMobService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeRespawnTextListener {

    EnemyMobService enemyMobService;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        for (var mob : gamePlayer.getMobs()) {
            enemyMobService.updateMobInfo(gamePlayer, mob);
        }
    }

}
