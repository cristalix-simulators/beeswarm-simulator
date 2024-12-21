package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerInitializeSproutEventListener {

    @GenericEventHandler
    public void onEvent(GamePlayerInitializeEvent<User> event) {

    }

}
