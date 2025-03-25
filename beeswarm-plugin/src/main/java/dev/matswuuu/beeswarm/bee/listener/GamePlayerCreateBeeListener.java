package dev.matswuuu.beeswarm.bee.listener;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class GamePlayerCreateBeeListener {

    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        event.getGamePlayer().getBees().addAll(Collections.nCopies(25, null));
    }

}
