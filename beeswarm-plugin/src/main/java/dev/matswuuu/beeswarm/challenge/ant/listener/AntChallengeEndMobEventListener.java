package dev.matswuuu.beeswarm.challenge.ant.listener;

import dev.matswuuu.beeswarm.event.challenge.ant.AntChallengeEndEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class AntChallengeEndMobEventListener {

    @BukkitSync
    @GenericEventHandler
    public void onEvent(AntChallengeEndEvent event) {
        var gamePlayer = event.getGamePlayer();
        var data = event.getData();

        for (var ant : data.getAnts()) {
            new EnemyMobDieEvent<>(gamePlayer, ant).callEvent();
        }

        var lawnmower = data.getLawnmower();
        if (lawnmower != null) {
            var lawnmowerEntity = lawnmower.getEntity();
            if (lawnmowerEntity != null) {
                lawnmowerEntity.die();
//                ModTransferManager.get().send(ModTransferChannel.REMOVE_ENTITY, gamePlayer, lawnmower.getUuid());
            }
        }
    }

}
