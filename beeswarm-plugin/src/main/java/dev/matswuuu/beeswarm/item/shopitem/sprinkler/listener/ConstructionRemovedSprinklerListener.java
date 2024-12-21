package dev.matswuuu.beeswarm.item.shopitem.sprinkler.listener;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ConstructionRemovedSprinklerListener {

    FieldService fieldService;

    @GenericEventHandler
    public void onEvent(ConstructionRemovedEvent event) {
        if (!(event.getConstruction() instanceof SprinklerConstruction sprinklerConstruction)) return;

        var user = UserUtil.getUser(sprinklerConstruction.getOwnerId());
        var sprinklerLocation = sprinklerConstruction.getLocation();
        var field = fieldService.getField(sprinklerLocation);
        ModTransferManager.get().send(ModTransferChannel.DESTROY_SPRINKLER, user,
                field.getWorld(),
                sprinklerLocation.getX(),
                sprinklerLocation.getY(),
                sprinklerLocation.getZ()
        );
    }

}
