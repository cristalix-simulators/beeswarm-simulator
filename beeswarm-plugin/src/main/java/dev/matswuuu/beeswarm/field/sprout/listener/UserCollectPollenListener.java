package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class UserCollectPollenListener {

    @GenericEventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        var sprout = event.getField().getSprout();
        if (sprout == null) return;

        var uuid = event.getGamePlayer().getId();
        var pollen = (long) event.getPollen();
        sprout.getCollected().merge(uuid, pollen, Long::sum);
    }

}
