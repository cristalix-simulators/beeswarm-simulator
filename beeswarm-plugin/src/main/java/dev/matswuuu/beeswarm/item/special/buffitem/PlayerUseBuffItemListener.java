package dev.matswuuu.beeswarm.item.special.buffitem;

import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class PlayerUseBuffItemListener {

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<BuffItem> event) {
        new EffectStartEvent<>(event.getGamePlayer(), event.getItem()).callEvent();
    }

}
