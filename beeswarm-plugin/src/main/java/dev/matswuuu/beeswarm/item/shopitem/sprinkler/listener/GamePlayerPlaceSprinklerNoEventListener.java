package dev.matswuuu.beeswarm.item.shopitem.sprinkler.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.sprinkler.GamePlayerPlaceSprinklerEvent;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.Sound;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerPlaceSprinklerNoEventListener {

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onEvent(GamePlayerPlaceSprinklerEvent event) {
        if (event.getSprinkler() == null) {
            var user = event.getGamePlayer();
            GamePlayerUtil.playSound(user, Sound.ENTITY_VILLAGER_NO);
            MessageUtil.sendMessage(user, I18N.BEESWARM_WORLD_CONSTRUCTION_SPRINKLER_NULL);
            event.setCancelled(true);
        }
    }

}
