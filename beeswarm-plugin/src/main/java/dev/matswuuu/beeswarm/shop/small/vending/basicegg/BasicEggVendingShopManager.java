package dev.matswuuu.beeswarm.shop.small.vending.basicegg;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserRequestShopItemUpdateEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BasicEggVendingShopManager {

    UserRepository userRepository;
    GuideService guideService;

    private long getPrice(User user) {
        var basicEgg = user.getItems().get(ItemName.BASIC_EGG);
        var beesAmount = ObjectUtils.countNotNull(user.getBees());
        var currentEggIndex = beesAmount - 1;
        if (basicEgg != null) currentEggIndex += basicEgg.getAmount();

        if (currentEggIndex > 21) return 10_000_000;

        var base = 1000D;
        var price = base;

        for (int i = 0; i < currentEggIndex - 1; i++)
            price = 1.5 * price + base / (i + 1);

        var stringPrice = Long.toString((long) price);
        return Long.parseLong(stringPrice.substring(0, 2) + "0".repeat(stringPrice.length() - 2));
    }

    @GenericEventHandler
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<BasicEggVendingShop> event) {
        event.setHoneyPrice(getPrice(event.getGamePlayer()));
    }

    @GenericEventHandler
    public void onUserRequestShopItemUpdate(UserRequestShopItemUpdateEvent<BasicEggVendingShop> event) {
        event.setHoneyPrice(getPrice(event.getGamePlayer()));
    }

    @GenericEventHandler
    public void onUserBuyItem(UserBuyShopItemEvent<BasicEggVendingShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var price = getPrice(user);

        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return;
        }

        if (user.getGuideState().getCurrentNpc() == 5)
            guideService.start(user, 6);

        userRepository.changeHoneyAmount(user, -price);
        userRepository.changeItemAmount(user, ItemName.BASIC_EGG, 1);
    }

}
