package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EffectScheduled {

    GamePlayerService gamePlayerService;
    EffectService effectService;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void checkEnd() {
        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            var effects = gamePlayer.getEffects().values();
            for (var effect : effects) {
                if (!effect.isTickable()) continue;

                if (effect.isEnded()) {
                    effectService.stopEffect(gamePlayer, effect);
                }
            }
        }
    }

}