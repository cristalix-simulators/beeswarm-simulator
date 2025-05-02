package dev.matswuuu.beeswarm.booster.listener;

import dev.matswuuu.beeswarm.booster.service.BoosterService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeBoosterEventListener {

    BoosterService boosterService;

    @GenericEventHandler
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var player = Set.of(event.getPlayer());
        var boosters = boosterService.getRunningBoosters().values();
        for (var booster : boosters) {
            boosterService.applyBooster(booster, player);
        }
    }

}
