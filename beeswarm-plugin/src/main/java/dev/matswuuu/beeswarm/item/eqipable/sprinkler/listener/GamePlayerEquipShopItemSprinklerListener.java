package dev.matswuuu.beeswarm.item.eqipable.sprinkler.listener;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.item.eqipable.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.item.eqipable.sprinkler.SprinklerService;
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
    public void onEvent(UserEquipShopItemEvent<Sprinkler> event) {
        var previous = event.getPreviousItem();
        if (previous != null) {
            sprinklerService.removeAll(previous);
            StatUtil.merge(event.getGamePlayer(), previous.getBuffs(), -1);
        }
    }

}
