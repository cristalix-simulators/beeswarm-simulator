package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.structure.blender.Blender;
import dev.matswuuu.beeswarm.structure.blender.BlenderMenu;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerPressStructureEventListener {

    BlenderMenu blenderMenu;

    @GenericEventHandler
    public void onEvent(UserPressStructureEvent<Blender> event) {
        var gamePlayer = event.getGamePlayer();
        var structureName = event.getStructure().getName();
        blenderMenu.open(gamePlayer, structureName);
    }

}
