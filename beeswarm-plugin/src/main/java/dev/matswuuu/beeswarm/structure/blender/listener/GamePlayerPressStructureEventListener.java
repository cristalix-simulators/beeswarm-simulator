package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.structure.blender.Blender;
import dev.matswuuu.beeswarm.structure.blender.BlenderScreenService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerPressStructureEventListener {

    BlenderScreenService blenderScreenService;

    @GenericEventHandler
    public void onEvent(UserPressStructureEvent<Blender> event) {
        var gamePlayer = event.getGamePlayer();
        var structureName = event.getStructure().getName();
        blenderScreenService.open(gamePlayer, structureName);
    }

}
