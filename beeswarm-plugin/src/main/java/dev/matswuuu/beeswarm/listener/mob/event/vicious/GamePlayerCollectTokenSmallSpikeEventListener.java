package dev.matswuuu.beeswarm.listener.mob.event.vicious;

import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.SmallSpikeToken;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.service.mob.event.RogueViciousBeeService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectTokenSmallSpikeEventListener {

    RogueViciousBeeService viciousBeeService;

    @GenericEventHandler
    public void onEvent(UserCollectTokenEvent<SmallSpikeToken> event) {
        var gamePlayer = event.getGamePlayer();
        viciousBeeService.spawnViciousBee(gamePlayer);
    }

}
