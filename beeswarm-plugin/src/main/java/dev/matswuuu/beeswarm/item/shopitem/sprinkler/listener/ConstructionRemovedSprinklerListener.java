package dev.matswuuu.beeswarm.item.shopitem.sprinkler.listener;

import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.item.shopitem.sprinkler.SprinklerManager;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ConstructionRemovedSprinklerListener {

    SprinklerManager sprinklerManager;

    @GenericEventHandler
    public void onEvent(ConstructionRemovedEvent event) {
        if (event.getConstruction() instanceof SprinklerConstruction sprinklerConstruction) {
            var user = UserUtil.getUser(sprinklerConstruction.getOwnerId());
            sprinklerManager.removeConstruction(user, sprinklerConstruction);
        }
    }

}
