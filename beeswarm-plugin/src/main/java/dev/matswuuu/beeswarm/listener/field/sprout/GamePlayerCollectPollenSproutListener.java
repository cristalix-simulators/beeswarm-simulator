package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.event.user.pollen.GamePlayerCollectPollenEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerCollectPollenSproutListener {

    @GenericEventHandler
    public void onUserCollectPollen(GamePlayerCollectPollenEvent event) {
        var sprout = event.getField().getSprout();
        if (sprout != null) {
            var playerId = event.getGamePlayer().getId();
            var pollen = (long) event.getPollen();
            sprout.addCollected(playerId, pollen);
        }
    }

}
