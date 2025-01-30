package dev.matswuuu.beeswarm.listener.challenge.ant;

import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.service.challenge.ant.AntChallengeService;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectPollenAntChallengeEventListener {

    AntChallengeService antChallengeService;
    AntChallengeConfiguration challengeConfiguration;

    @GenericEventHandler
    public void onEvent(UserCollectPollenEvent event) {
        var gamePlayer = event.getGamePlayer();
        var playerId = gamePlayer.getId();
        var data = antChallengeService.getData(playerId);

        var challengeField = challengeConfiguration.getAntField();
        if (event.getField().equals(challengeField) && data == null) {
            event.setCancelled(true);
            return;
        }

        if (data != null) {
            var pollen = event.getPollen();
            var collected = data.getCollected();
            var required = data.getRequired();

            if (collected + pollen >= required) {
                var isNewRound = data.startRound(required + challengeConfiguration.getRequirementPerRound());
                if (isNewRound) antChallengeService.startRound(gamePlayer);
            } else {
                data.setCollected((long) (collected + pollen));
            }
        }
    }

}
