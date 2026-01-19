package dev.matswuuu.beeswarm.stat.listener;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StativeEquippedEventListener {

    StatService statService;

    @GenericEventHandler(inheritedEvents = true)
    public void onEvent(StativeEquippedEvent<?> event) {
        var gamePlayer = event.getGamePlayer();
        var stative = event.getStative();
        statService.equipStative(gamePlayer, stative);
    }

}
