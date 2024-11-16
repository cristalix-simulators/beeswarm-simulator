package dev.matswuuu.beeswarm.listener.guide;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserEquipShopItemGuideListener {

    GuideService guideService;

    @GenericEventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent<?> event) {
        if (!event.getCurrentItem().getName().equals(ItemName.RAKE)) return;

        var user = event.getGamePlayer();
        if (user.getGuideState().getCurrentNpc() == 4)
            guideService.start(event.getGamePlayer(), 5);
    }

}
