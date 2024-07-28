package dev.matswuuu.beeswarm.hive.bee.ability.goo;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.item.special.goo.GooManager;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerCollectGumdropsTokenListener implements Listener {

    GooManager gooManager;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<GumdropBarrage> event) {
        var token = event.getToken();
        gooManager.gumdrop(event.getGamePlayer(), token.getRadius(), token.getAmount());
    }

}