package dev.matswuuu.beeswarm.hive.bee.ability.flowertsunami;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.beamstorm.BeamStorm;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectTsunamiTokenEventListener {

    @GenericEventHandler
    public void onEvent(UserCollectTokenEvent<FlowerTsunamiAbility> event) {

    }

}
