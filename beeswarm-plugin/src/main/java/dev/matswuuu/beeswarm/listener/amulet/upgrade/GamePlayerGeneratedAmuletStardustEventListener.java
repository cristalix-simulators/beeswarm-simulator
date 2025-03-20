package dev.matswuuu.beeswarm.listener.amulet.upgrade;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.amulet.AmuletGeneratedEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.Humanizer;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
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
        var amuletName = event.getAmulet().getName();
        var amuletDefinition = amuletService.getAmuletDefinition(amuletName);

        var range = amuletDefinition.getStardustAmount();
        var amount = RandomUtils.nextInt(range.min(), range.max());

        playerService.addItem(gamePlayer, ItemName.STARDUST, amount);

        var key = Humanizer.of(amount)
                .key1(I18N.BEESWARM_CHAT_AMULET_GOT_STARDUST_1)
                .key2(I18N.BEESWARM_CHAT_AMULET_GOT_STARDUST_2)
                .get();
        I18n.sendTranslatableMessage(gamePlayer, key, amount);
    }

}
