package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class PlayerUseBoostItemListener implements Listener {

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<BoostItem> event) {
        var user = event.getGamePlayer();
        var item = event.getItem();
        var userEffects = user.getEffects();

        var unusable = item.getUnusable();
        for (var unusableItem : unusable) {
            var effects = userEffects.get(unusableItem);
            if (effects != null)
                for (var effect : effects)
                    new UserEffectEndEvent<>(user, effect).callEvent();
        }

        var itemName = item.getName();
        if (userEffects.containsKey(itemName))
            for (var effect : userEffects.get(itemName))
                new UserEffectEndEvent<>(user, effect).callEvent();

        new UserEffectStartEvent<>(user, item).callEvent();
    }

}