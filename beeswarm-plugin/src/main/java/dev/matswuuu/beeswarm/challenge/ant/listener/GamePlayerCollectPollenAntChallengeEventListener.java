package dev.matswuuu.beeswarm.challenge.ant.listener;

import dev.matswuuu.beeswarm.challenge.ant.AntChallengeService;
import dev.matswuuu.beeswarm.event.user.pollen.PlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectPollenAntChallengeEventListener
        implements BukkitEventListener<PlayerCollectPollenEvent> {

    AntChallengeService antChallengeService;
    AntChallengeConfiguration challengeConfiguration;

    @Override
    public void onEvent(PlayerCollectPollenEvent event) {
        var gamePlayer = event.getGamePlayer();
        var playerId = gamePlayer.getId();
        var data = antChallengeService.getData(playerId);

        var challengeField = challengeConfiguration.getAntField();
        if (event.getField().getName().equals(challengeField.getName()) && data == null) {
            event.setCancelled(true);
            return;
        }

        MinecraftServer.SERVER.postToMainThread(() -> {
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
        });
    }

}
