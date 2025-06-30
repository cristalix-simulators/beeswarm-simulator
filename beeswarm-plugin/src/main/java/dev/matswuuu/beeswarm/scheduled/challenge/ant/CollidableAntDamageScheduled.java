package dev.matswuuu.beeswarm.scheduled.challenge.ant;

import dev.matswuuu.beeswarm.entity.mob.enemy.ant.CollidableAnt;
import dev.matswuuu.beeswarm.service.challenge.ant.AntChallengeService;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CollidableAntDamageScheduled {

    AntChallengeService antChallengeService;

    @BukkitSync
    @Scheduled(fixedRate = 50)
    public void run() {
        for (var e : antChallengeService.getActive().entrySet()) {
            var data = e.getValue();
            var player = Bukkit.getPlayer(e.getKey());
            if (player == null) continue;

            var playerBoundingBox = PlayerUtil.getEntity(player).getBoundingBox();

            for (var ant : data.getAnts()) {
                if (ant instanceof CollidableAnt collidableAnt && collidableAnt.intersectPlayer(playerBoundingBox))
                    player.damage(ant.getDamage());
            }

            var lawnmower = data.getLawnmower();
            if (lawnmower != null && lawnmower.intersectPlayer(playerBoundingBox)) {
                player.damage(lawnmower.getDamage());
            }
        }
    }

}
