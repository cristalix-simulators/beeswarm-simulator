package dev.matswuuu.beeswarm.stat.listener.subscriber;

import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerQuitStatUnsubscribeEventListener
        implements BukkitEventListener<GamePlayerQuitEvent<User>> {

    StatService statService;

    @Override
    public void onEvent(GamePlayerQuitEvent<User> event) {
        var gamePlayer = event.getPlayer();
        statService.unsubscribe(gamePlayer.getUniqueId());
    }

}
