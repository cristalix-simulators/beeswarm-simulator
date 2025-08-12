package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.event.CollidableIntersectEvent;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CollidableObjectService {

    Set<Collidable> collidables = Collections.synchronizedSet(new HashSet<>());
    GamePlayerService gamePlayerService;
    SchedulerService schedulerService;

    @Async
    @Scheduled(fixedRate = 150)
    public void updateState() {
        var gamePlayers = gamePlayerService.<User>getOnlineGamePlayers();
        var current = System.currentTimeMillis();
        collidables.removeIf(collidable -> {
            var removeTime = collidable.getRemoveTime();
            if (removeTime != -1 && current > removeTime) return true;

            var world = collidable.getWorld();
            var bb = collidable.getBoundingBox();

            for (var gamePlayer : gamePlayers) {
                if (!collidable.canCollide(gamePlayer)) continue;

                var player = gamePlayer.getPlayer();
                if (!player.getWorld().equals(world)) continue;

                var playerBB = PlayerUtil.getEntity(player).boundingBox;
                if (bb.intersects(playerBB)) {
                    schedulerService.runTask(() -> new CollidableIntersectEvent(gamePlayer, collidable).callEvent());
                    return collidable.isAutoRemove();
                }
            }

            return false;
        });
    }

    public void addCollidable(Collidable collidable) {
        collidables.add(collidable);
    }

    public void removeCollidable(Collidable collidable) {
        collidables.remove(collidable);
    }

}
