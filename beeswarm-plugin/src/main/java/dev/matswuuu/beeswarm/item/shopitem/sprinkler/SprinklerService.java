package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.event.construction.ConstructionCreatedEvent;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.event.sprinkler.GamePlayerPlaceSprinklerEvent;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.springframework.stereotype.Service;

@Service
public class SprinklerService {

    public void place(User user) {
        var sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);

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

        ModTransferManager.get().send(ModTransferChannel.PLACE_SPRINKLER, user,
                sprinkler.getName(),
                event.getField().getWorld(),
                sprinklerLocation.getX(),
                sprinklerLocation.getY(),
                sprinklerLocation.getZ(),
                (int) userStatMap.getValue(StatName.SPRINKLER_RATE)
        );
    }

    public void removeAll(Sprinkler sprinkler) {
        for (var construction : sprinkler.getConstructions())
            new ConstructionRemovedEvent(construction,
                    ConstructionRemovedEvent.RemoveCause.CUSTOM).callEvent();;
    }

}
