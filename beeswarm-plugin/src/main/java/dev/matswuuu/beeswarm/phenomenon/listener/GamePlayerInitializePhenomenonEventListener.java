package dev.matswuuu.beeswarm.phenomenon.listener;

import dev.matswuuu.beeswarm.phenomenon.PhenomenonService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializePhenomenonEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    PhenomenonService phenomenonService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var player = Set.of(event.getPlayer());
        var activePhenomenons = phenomenonService.getActivePhenomenons().values();
        for (var phenomenonData : activePhenomenons) {
            phenomenonService.sendPhenomenon(phenomenonData, player);
        }
    }

}
