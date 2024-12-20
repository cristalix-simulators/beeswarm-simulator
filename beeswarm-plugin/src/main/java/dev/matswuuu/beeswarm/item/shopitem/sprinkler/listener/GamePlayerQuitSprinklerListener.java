package dev.matswuuu.beeswarm.item.shopitem.sprinkler.listener;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.item.shopitem.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.item.shopitem.sprinkler.SprinklerManager;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerQuitSprinklerListener {

    SprinklerManager sprinklerManager;

    @GenericEventHandler
    public void onEvent(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        var sprinkler = user.getEquipment().get(Equipment.SPRINKLER);
        if (sprinkler != null) sprinklerManager.removeAll((Sprinkler) sprinkler);
    }

}
