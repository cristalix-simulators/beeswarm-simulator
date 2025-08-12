package dev.matswuuu.beeswarm.entity.mob.event;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobService {

    Set<EventMob> mobs = new HashSet<>();
    GamePlayerService gamePlayerService;

    @Async
    @Scheduled(fixedRate = 150)
    public void updateTarget() {
        var gamePlayers = gamePlayerService.<User>getOnlineGamePlayers();

        for (var mob : mobs) {
            var enemyMob = (EnemyMob) mob;
            var mobArea = mob.getArea();
            var activePlayers = mob.getActivePlayers();

            for (var gamePlayer : gamePlayers) {
                var player = gamePlayer.getPlayer();
                var playerId = gamePlayer.getId();
                var intersects = mobArea.contains(player.getLocation());

                if (intersects && !activePlayers.contains(playerId)) {
                    activePlayers.add(playerId);
                    gamePlayer.getTargetMobs().add(enemyMob);
                    enemyMob.getEntity().updateCustomNBT(nbt -> {
                        nbt.setBoolean(NBTKey.TARGET, true);
                        return nbt;
                    });
                } else if (!intersects && activePlayers.contains(playerId)) {
                    activePlayers.remove(playerId);
                    gamePlayer.getTargetMobs().remove(enemyMob);
                    enemyMob.getEntity().updateCustomNBT(nbt -> {
                        nbt.setBoolean(NBTKey.TARGET, false);
                        return nbt;
                    });
                }
            }
        }
    }

    public void addMob(EventMob mob) {
        mobs.add(mob);
    }

    public void removeMob(EventMob mob) {
        mobs.remove(mob);
        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            gamePlayer.getTargetMobs().remove(mob);
        }
    }

}
