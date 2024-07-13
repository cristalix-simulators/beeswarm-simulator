package org.matswuuu.invoice.subscription;

import dev.matswuuu.event.gameplayer.GamePlayerInitializeEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.passiveability.UserEquipPassiveAbilityEvent;
import org.matswuuu.user.data.User;
import org.springframework.stereotype.Component;

@Component
public class UserInitializeSubscriptionsListener implements Listener {

    @EventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        for (var subscription : user.getSubscriptions().values())
            new UserEquipPassiveAbilityEvent(user, subscription).callEvent();
    }

}
