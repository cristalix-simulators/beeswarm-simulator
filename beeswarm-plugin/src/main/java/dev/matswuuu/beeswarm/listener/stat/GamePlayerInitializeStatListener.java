package dev.matswuuu.beeswarm.listener.stat;

import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeStatListener {

    StatService statService;

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        statService.fillMap(event.getGamePlayer().getStatMap());
    }

}
