package dev.matswuuu.beeswarm.stat.listener;

import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class StativeUnequippedEventListener {

    @GenericEventHandler(inheritedEvents = true)
    public void onEvent(StativeUnequippedEvent<?> event) {
        var gamePlayer = event.getGamePlayer();
        var stative = event.getStative();
        StatUtil.merge(gamePlayer, stative.getStats(), -1);
    }

}
