package dev.matswuuu.beeswarm.listener.challenge.ant;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.challenge.ant.AntChallengeEndEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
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
                ModTransferManager.get().send(ModTransferChannel.REMOVE_ENTITY, gamePlayer, lawnmower.getUuid());
            }
        }
    }

}
