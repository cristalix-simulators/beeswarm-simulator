package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.shop.configuration.amulet.AbstractAmuletShop;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletShopManager {

    UserRepository userRepository;
    ShopService shopService;
    AmuletService amuletService;

    @GenericEventHandler
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<AbstractAmuletShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var shop = event.getShop();
        var itemData = shop.getItems().getFirst();
        var userLimitedItems = user.getLimitedItemsPurchased();
        var itemName = itemData.getItemName();

        ModTransferManager.get().send(MessageChannel.SMALL_SHOP_LOAD, user,
                shop.getName(),
                itemName,
                itemData.getHoneyPrice(),
                itemData.getItemPrice(),
                userLimitedItems.getOrDefault(itemName, 0L) == itemData.getLimit(),
                itemData.isDisposable(),
                1L,
                false
        );
    }

    @GenericEventHandler
    public void onUserBuyShopItemEvent(UserBuyShopItemEvent<AbstractAmuletShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var amuletName = event.getItemName();
        var itemData = event.getShop().getItem(amuletName);
        if (!shopService.validateLimitNotReached(user, itemData)) return;
        if (!shopService.validateEnoughHoney(user, itemData, 1)) return;
        if (!shopService.validateEnoughItems(user, itemData, 1)) return;

        user.setHoney(user.getHoney() - (double) (itemData.getHoneyPrice()));
        userRepository.changeItemAmount(user, itemData.getItemPrice(), -1);
        amuletService.giveAmulet(user, Map.of(amuletName, 1D));
    }

}
