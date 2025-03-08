package dev.matswuuu.beeswarm.shop.small.vending.amulet;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.item.amulet.AmuletManager;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletShopManager {

    UserRepository userRepository;
    ShopService shopService;
    AmuletService amuletService;

    @GenericEventHandler
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<AmuletShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var shop = event.getShop();
        var itemData = (SmallShopItemData) shop.getItemData();
        var userLimitedItems = user.getLimitedItemsPurchased();
        var itemName = itemData.getItemName();

        ModTransferManager.get().send(ModTransferChannel.SMALL_SHOP_LOAD, user,
                shop.getName(),
                itemName,
                itemData.getHoneyPrice(),
                itemData.getItemPrice(),
                userLimitedItems.getOrDefault(itemName, 0L) == itemData.getLimit(),
                List.of(1L),
                1L,
                false
        );
    }

    @GenericEventHandler
    public void onUserBuyShopItemEvent(UserBuyShopItemEvent<AmuletShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();

        var itemData = event.getShop().getItem();
        if (!shopService.validateLimitNotReached(user, itemData)) return;
        if (!shopService.validateEnoughHoney(user, itemData, 1)) return;
        if (!shopService.validateEnoughItems(user, itemData, 1)) return;

        user.setHoney(user.getHoney() - (double) (itemData.getHoneyPrice()));
        userRepository.changeItemAmount(user, itemData.getItemPrice(), -1);
        amuletService.giveAmulet(user, event.getItemName());
    }

}
