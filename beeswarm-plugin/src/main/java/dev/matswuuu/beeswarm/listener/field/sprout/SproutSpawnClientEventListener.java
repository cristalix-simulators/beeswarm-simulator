package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.beeswarm.field.sprout.SproutManager;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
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
    SproutManager sproutManager;

    @GenericEventHandler
    public void onEvent(UserSproutSpawnEvent event) {
        var field = event.getField();
        for (var player : gamePlayerService.getOnlinePlayers())
            sproutManager.sendInfo(player, field);
    }

}
