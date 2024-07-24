package dev.matswuuu.beeswarm.hive.listener;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class UserCreateBeesListener implements Listener {

    @EventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var user = event.getGamePlayer();
        var bees = user.getBees();
        for (int i = 0; i < 25; i++)
            bees.add(null);
    }

}
