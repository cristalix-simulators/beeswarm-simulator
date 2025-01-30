package dev.matswuuu.beeswarm.listener.challenge.ant;

import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.service.challenge.ant.AntChallengeService;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerDefeatEnemyMobAntChallengeEventListener {

    AntChallengeService antChallengeService;

    @GenericEventHandler
    public void onEvent(UserDefeatEnemyMobEvent<?> event) {
        var gamePlayer = event.getGamePlayer();
        var data = antChallengeService.getData(gamePlayer.getId());
        if (data != null) {
            data.getAnts().remove(event.getMob());
            data.setScore(data.getScore() + 1);
        }
    }

}
