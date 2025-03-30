package dev.matswuuu.beeswarm.item.eqipable.sprinkler.listener;

import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.item.eqipable.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.item.eqipable.sprinkler.SprinklerService;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.utils.StatUtil;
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
    public void onEvent(StativeEquippedEvent<Sprinkler> event) {
        var gamePlayer = event.getGamePlayer();
        var previous = (Sprinkler) gamePlayer.getEquipment().get(Equipment.SPRINKLER);
        if (previous != null) {
            sprinklerService.removeAll(previous);
        }
    }

}
