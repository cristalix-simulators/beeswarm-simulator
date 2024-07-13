package org.matswuuu.hive.listener;

import dev.matswuuu.event.gameplayer.GamePlayerCreateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.user.data.User;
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
