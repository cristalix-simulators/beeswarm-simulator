package dev.matswuuu.beeswarm.bee.ability.listener.mark;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerQuitMarkEventListener {

    AbilityMarkManager abilityMarkManager;

    @GenericEventHandler
    public void onEvent(GamePlayerQuitEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        abilityMarkManager.removeMarks(gamePlayer);
    }

}
