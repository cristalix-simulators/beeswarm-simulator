package dev.matswuuu.beeswarm.item.special.buffitem;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class PlayerUseBuffItemListener implements Listener {

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<BuffItem> event) {
        new UserEffectStartEvent(event.getGamePlayer(), event.getItem()).callEvent();
    }

}
