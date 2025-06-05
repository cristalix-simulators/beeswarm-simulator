package dev.matswuuu.beeswarm.stat.listener;

import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StativeUnequippedEventListener {

    StatService statService;

    @GenericEventHandler(inheritedEvents = true)
    public void onEvent(StativeUnequippedEvent<?> event) {
        var gamePlayer = event.getGamePlayer();
        var stative = event.getStative();
        statService.mergeStats(gamePlayer, stative.getStats(), -1);
    }

}
