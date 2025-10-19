package dev.matswuuu.beeswarm.item.sprinkler.listener;

import dev.matswuuu.beeswarm.item.sprinkler.ServerSprinkler;
import dev.matswuuu.beeswarm.item.sprinkler.SprinklerService;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerQuitSprinklerListener {

    SprinklerService sprinklerService;

    @GenericEventHandler
    public void onEvent(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        var sprinkler = user.getEquipment(EquipmentKey.SPRINKLER);
        if (sprinkler != null) sprinklerService.removeAll((ServerSprinkler) sprinkler);
    }

}
