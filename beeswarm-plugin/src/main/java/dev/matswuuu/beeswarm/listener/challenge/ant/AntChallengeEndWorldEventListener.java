package dev.matswuuu.beeswarm.listener.challenge.ant;

import dev.matswuuu.beeswarm.event.challenge.ant.AntChallengeEndEvent;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AntChallengeEndWorldEventListener {

    GameWorldService gameWorldService;
    AntChallengeConfiguration challengeConfiguration;

    @BukkitSync
    @GenericEventHandler
    public void onEvent(AntChallengeEndEvent event) {
        var player = event.getPlayer();
        var playerWorld = player.getWorld();
        var gameWorld = gameWorldService.getGameWorld(playerWorld);
        var challengeWorld = challengeConfiguration.getAntField().getWorld();

        if (gameWorld.getName().equals(challengeWorld)) {
            gameWorldService.teleportToSpawn(player, challengeWorld);
        }
    }

}
