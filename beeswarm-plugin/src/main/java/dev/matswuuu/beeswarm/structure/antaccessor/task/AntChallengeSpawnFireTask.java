package dev.matswuuu.beeswarm.structure.antaccessor.task;

import dev.matswuuu.beeswarm.mob.enemy.ant.fire.FireAnt;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Scheduler(period = 10)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AntChallengeSpawnFireTask implements Runnable {

    AntChallengeManager antChallengeManager;

    @Override
    public void run() {
        for (var e : antChallengeManager.getActive().entrySet()) {
            var player = Bukkit.getPlayer(e.getKey());

            for (var ant : e.getValue().getAnts()) {
                if (ant instanceof FireAnt fireAnt)
                    fireAnt.updateBlocks(player);
            }
        }
    }

}
