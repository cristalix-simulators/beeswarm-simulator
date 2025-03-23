package dev.matswuuu.beeswarm.bee.ability.listener.goo;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.goo.GumdropBarrage;
import dev.matswuuu.beeswarm.item.special.goo.GooManager;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectGumdropsTokenListener {

    GooManager gooManager;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<GumdropBarrage> event) {
        var token = event.getToken();
        gooManager.gumdrop(event.getGamePlayer(), token.getRadius(), token.getAmount());
    }

}