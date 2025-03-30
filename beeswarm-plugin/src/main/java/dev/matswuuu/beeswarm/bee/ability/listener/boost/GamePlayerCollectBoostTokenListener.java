package dev.matswuuu.beeswarm.bee.ability.listener.boost;

import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.boost.BoostAbility;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerCollectBoostTokenListener {

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BoostAbility> event) {
        new EffectStartEvent<>(event.getGamePlayer(), event.getToken()).callEvent();
    }

}
