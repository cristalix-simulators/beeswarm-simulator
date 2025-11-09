package dev.matswuuu.beeswarm.passive.listener;

import dev.matswuuu.beeswarm.passive.PassiveAbilityService;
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
public class GamePlayerInitializePassiveAbilityEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    PassiveAbilityService passiveAbilityService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        passiveAbilityService.updatePassives(gamePlayer);
    }

}
