package dev.matswuuu.beeswarm.bee.ability.listener.mark;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.ability.mark.Mark;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectMarkTokenListener {

    FieldService fieldService;
    AbilityMarkManager abilityMarkManager;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Mark> event) {
        var gamePlayer = event.getGamePlayer();
        var bee = event.getBee();
        var token = event.getToken();
        var location = fieldService.getField(event.getFlowerBlock()).getRandomFlowerBlock().getLocation();
        abilityMarkManager.addMark(gamePlayer, bee, token, location);
    }

}
