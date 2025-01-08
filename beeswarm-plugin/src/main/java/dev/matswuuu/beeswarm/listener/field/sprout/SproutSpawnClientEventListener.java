package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutSpawnClientEventListener {

    GamePlayerService gamePlayerService;
    SproutService sproutService;

    @GenericEventHandler
    public void onEvent(UserSproutSpawnEvent event) {
        var field = event.getField();
        for (var player : gamePlayerService.getOnlinePlayers())
            sproutService.sendInfo(player, field);
    }

}
