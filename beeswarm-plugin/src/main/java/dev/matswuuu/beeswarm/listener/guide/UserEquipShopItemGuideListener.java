package dev.matswuuu.beeswarm.listener.guide;

import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.EquipableItem;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.item.eqipable.tool.Tool;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserEquipShopItemGuideListener {

    GuideService guideService;

    @GenericEventHandler
    public void onUserEquipShopItem(StativeEquippedEvent<EquipableItem> event) {
        if (!event.getStative().getName().equals(ItemName.NOOB_SCOOPER)) return;

        var user = event.getGamePlayer();
        if (user.getGuideState().getCurrentNpc() == 4)
            guideService.start(event.getGamePlayer(), 5);
    }

}
