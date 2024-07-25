package dev.matswuuu.beeswarm.item.special.nightbell;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class PlayerUseNightBellListener implements Listener {

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<NightBell> event) {
        for (var w : Bukkit.getWorlds())
            w.setTime(12_250);
    }

}