package dev.matswuuu.beeswarm.item.shopitem.sprinkler.listener;

import dev.matswuuu.beeswarm.event.sprinkler.GamePlayerPlaceSprinklerEvent;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerPlaceSprinklerNoEventListener {

    @GenericEventHandler
    public void onEvent(GamePlayerPlaceSprinklerEvent event) {
        if (event.getSprinkler() == null) {
            var user = event.getGamePlayer();
            // todo: player sound villager no
            MessageUtil.sendMessage(user, "");
            event.setCancelled(true);
        }
    }

}
