package dev.matswuuu.beeswarm.hive.bee.ability.boost;

import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class PlayerCollectBoostTokenListener implements Listener {

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BoostAbility> event) {
        new UserEffectStartEvent(event.getGamePlayer(), event.getToken()).callEvent();
    }

}
