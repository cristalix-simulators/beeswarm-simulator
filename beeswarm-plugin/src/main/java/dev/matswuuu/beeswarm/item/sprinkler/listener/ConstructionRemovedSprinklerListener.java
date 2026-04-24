package dev.matswuuu.beeswarm.item.sprinkler.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.sprinkler.ServerSprinkler;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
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

        var owner = GamePlayerUtil.getGamePlayer(sprinklerConstruction.getOwnerId());
        if (owner != null) {
            owner.getItems(ServerSprinkler.class).values()
                    .forEach(sprinkler -> sprinkler.getConstructions().remove(sprinklerConstruction));
        }

        var sprinklerLocation = sprinklerConstruction.getLocation();
        var field = fieldService.getField(sprinklerLocation);
        if (field == null) return;

        ModTransferManager.get().sendAll(MessageChannel.DESTROY_SPRINKLER,
                field.getWorld(),
                sprinklerLocation.getX(),
                sprinklerLocation.getY(),
                sprinklerLocation.getZ()
        );
    }

}
