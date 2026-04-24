package dev.matswuuu.beeswarm.item.sprinkler;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.event.construction.ConstructionCreatedEvent;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.event.sprinkler.GamePlayerPlaceSprinklerEvent;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SprinklerService {

    public void place(User user) {
        var sprinkler = (ServerSprinkler) user.getEquipment(EquipmentKey.SPRINKLER);

        var event = new GamePlayerPlaceSprinklerEvent(user, sprinkler);
        event.callEvent();
        if (event.isCancelled()) return;

        var sprinklerLocation = event.getFlowerBlock()
                .getLocation().clone().subtract(0.5, 0, 0.5);
        var construction = new SprinklerConstruction(sprinklerLocation, user.getId());
        new ConstructionCreatedEvent(construction).callEvent();

        var constructions = sprinkler.getConstructions();
        constructions.add(construction);

        var userStatMap = user.getStatMap();
        if (constructions.size() > userStatMap.getValue(StatName.SPRINKLER_COUNT)) {
            new ConstructionRemovedEvent(constructions.removeFirst(),
                    ConstructionRemovedEvent.RemoveCause.CUSTOM).callEvent();
        }

        ModTransferManager.get().sendAll(MessageChannel.PLACE_SPRINKLER,
                sprinkler.getName(),
                event.getField().getWorld(),
                sprinklerLocation.getX(),
                sprinklerLocation.getY(),
                sprinklerLocation.getZ(),
                (int) userStatMap.getValue(StatName.SPRINKLER_RATE)
        );
    }

    public void removeAll(ServerSprinkler sprinkler) {
        for (var construction : List.copyOf(sprinkler.getConstructions())) {
            new ConstructionRemovedEvent(construction,
                    ConstructionRemovedEvent.RemoveCause.CUSTOM).callEvent();
        }
        sprinkler.getConstructions().clear();
    }

}
