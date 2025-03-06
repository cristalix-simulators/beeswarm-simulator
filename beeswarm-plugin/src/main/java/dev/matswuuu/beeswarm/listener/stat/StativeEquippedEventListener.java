package dev.matswuuu.beeswarm.listener.stat;

import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class StativeEquippedEventListener {

    @GenericEventHandler
    public void onEvent(StativeEquippedEvent event) {
        var gamePlayer = event.getGamePlayer();
        var stative = event.getStative();

    }

}
