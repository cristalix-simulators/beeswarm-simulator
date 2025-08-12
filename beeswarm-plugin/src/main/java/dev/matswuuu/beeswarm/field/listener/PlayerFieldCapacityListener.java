package dev.matswuuu.beeswarm.field.listener;

import dev.matswuuu.beeswarm.StatName;
import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PlayerFieldCapacityListener {

    @GenericEventHandler
    public void onUserIntersectField(UserIntersectFieldEvent event) {
        var gamePlayer = event.getGamePlayer();
        gamePlayer.setCurrentField(event.isIntersect() ? event.getField() : null);
    }

}
