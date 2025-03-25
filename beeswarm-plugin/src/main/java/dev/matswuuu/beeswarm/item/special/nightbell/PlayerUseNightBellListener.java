package dev.matswuuu.beeswarm.item.special.nightbell;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

@Component
public class PlayerUseNightBellListener {

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<NightBell> event) {
        for (var w : Bukkit.getWorlds())
            w.setTime(12_250);
    }

}