package dev.matswuuu.beeswarm.listener.amulet.upgrade;

import dev.matswuuu.beeswarm.event.amulet.AmuletGeneratedEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerGeneratedAmuletStardustEventListener {

    BeeSwarmGamePlayerService playerService;
    AmuletService amuletService;

    @GenericEventHandler
    public void onEvent(AmuletGeneratedEvent event) {
        var gamePlayer = event.getGamePlayer();
        var amuletType = event.getAmulet().getType();
        var amuletDefinition = amuletService.getAmuletDefinition(amuletType);
        var range = amuletDefinition.getStardustAmount();
        var amount = RandomUtils.nextInt(range.min(), range.max());
        playerService.addItem(gamePlayer, ItemName.STARDUST, amount);
    }

}
