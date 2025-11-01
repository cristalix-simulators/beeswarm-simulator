package dev.matswuuu.beeswarm.effect.listener;

import dev.matswuuu.beeswarm.effect.EffectService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeGlobalEffectEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    EffectService effectService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        for (var globalEffect : effectService.getGlobalEffects().values()) {
            effectService.startEffect(gamePlayer, globalEffect);
        }
    }

}
