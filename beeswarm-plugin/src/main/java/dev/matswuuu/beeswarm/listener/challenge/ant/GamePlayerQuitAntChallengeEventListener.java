package dev.matswuuu.beeswarm.listener.challenge.ant;

import dev.matswuuu.beeswarm.service.challenge.ant.AntChallengeService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerQuitAntChallengeEventListener {

    AntChallengeService antChallengeService;

    @GenericEventHandler
    public void onEvent(GamePlayerQuitEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        antChallengeService.endChallenge(gamePlayer);
    }

}
