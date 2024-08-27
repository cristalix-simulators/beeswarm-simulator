package dev.matswuuu.beeswarm.hive.listener;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class UserCreateBeesListener implements Listener {

    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        event.getGamePlayer().getBees().addAll(Collections.nCopies(25, null));
    }

}
