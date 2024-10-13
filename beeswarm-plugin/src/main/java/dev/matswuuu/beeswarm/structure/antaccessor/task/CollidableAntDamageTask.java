package dev.matswuuu.beeswarm.structure.antaccessor.task;

import dev.matswuuu.beeswarm.entity.mob.enemy.ant.CollidableAnt;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Scheduler(period = 1)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CollidableAntDamageTask implements Runnable {

    AntChallengeManager antChallengeManager;

    @Override
    public void run() {
        for (var e : antChallengeManager.getActive().entrySet()) {
            var data = e.getValue();
            var player = Bukkit.getPlayer(e.getKey());
            var playerBoundingBox = PlayerUtil.getEntity(player).getBoundingBox();

            for (var ant : data.getAnts()) {
                if (ant instanceof CollidableAnt collidableAnt && collidableAnt.intersectPlayer(playerBoundingBox))
                    player.damage(ant.getDamage());
            }

            var lawnmower = data.getLawnmower();
            if (lawnmower != null && lawnmower.intersectPlayer(playerBoundingBox))
                player.damage(lawnmower.getDamage());
        }
    }

}
