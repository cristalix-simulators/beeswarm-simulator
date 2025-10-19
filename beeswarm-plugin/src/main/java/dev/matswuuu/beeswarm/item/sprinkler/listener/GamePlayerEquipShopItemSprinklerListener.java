package dev.matswuuu.beeswarm.item.sprinkler.listener;

import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.item.sprinkler.ServerSprinkler;
import dev.matswuuu.beeswarm.item.sprinkler.SprinklerService;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerEquipShopItemSprinklerListener {

    SprinklerService sprinklerService;

    @GenericEventHandler
    public void onEvent(StativeEquippedEvent<ServerSprinkler> event) {
        var gamePlayer = event.getGamePlayer();
        var previous = (ServerSprinkler) gamePlayer.getEquipment(EquipmentKey.SPRINKLER);
        if (previous != null) {
            sprinklerService.removeAll(previous);
        }
    }

}
