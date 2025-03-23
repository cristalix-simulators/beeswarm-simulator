package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.annotation.security.Protecting;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserRequestShopItemUpdateEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SmallShopManager {

    ShopService shopService;

    private boolean isSmall(Shop<?> shop) {
        return shop.getItems().size() == 1;
    }

    @Protecting
    public void preOpenShop(User user, Shop<?> shop) {
        ModTransferManager.get().send(
                ModTransferChannel.SMALL_SHOP_PRE_OPEN, user, shop.getName());
    }

    @GenericEventHandler
    public void onUserPreOpenShop(UserPreOpenShopEvent<Shop<?>> event) {
        var user = event.getGamePlayer();
        var shop = event.getShop();
        if (isSmall(shop)) preOpenShop(user, shop);
    }

    @MessageHandler(ModTransferChannel.SMALL_SHOP_REQUEST_LOAD)
    public void onUserRequestSmallShopLoad(@Sender User user, String shopName) {
        var shop = shopService.getShop(shopName, Shop.class);
        if (isSmall(shop)) {
            new UserRequestSmallShopLoadEvent<>(user, shop).callEvent();
        }
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<Shop<?>> event) {
        var shop = event.getShop();
        if (!isSmall(shop)) return;

        var itemData = shop.getItems().getFirst();

        if (!event.isDataSet()) {
            event.setHoneyPrices(itemData.getHoneyPrice())
                    .setItemPrice(itemData.getItemPrice());
        }

        var user = event.getGamePlayer();
        var userItems = user.getItems();
        var userLimitedItems = user.getLimitedItemsPurchased();

        var itemName = itemData.getItemName();

        ModTransferManager.get().send(ModTransferChannel.SMALL_SHOP_LOAD, user,
                shop.getName(),
                itemName,
                event.getHoneyPrices(),
                event.getItemPrice(),
                userLimitedItems.getOrDefault(itemName, 0L) == itemData.getLimit(),
                itemData.isDisposable(),
                itemData.getBasicAmount(),
                userItems.containsKey(itemName) && userItems.get(itemName) instanceof AbstractShopItem
        );
    }

    @MessageHandler(ModTransferChannel.SMALL_SHOP_REQUEST_UPDATE_ITEM)
    public void onRequestUpdateItem(@Sender User user, String shopName) {
        new UserRequestShopItemUpdateEvent<>(user, shopService.getShop(shopName)).callEvent();
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserRequestUpdateItem(UserRequestShopItemUpdateEvent<Shop<?>> event) {
        var shop = event.getShop();
        if (!isSmall(shop)) return;

        var user = event.getGamePlayer();
        var userItems = user.getItems();
        var itemData = shop.getItems().getFirst();
        var itemName = itemData.getItemName();

        ModTransferManager.get().send(ModTransferChannel.SHOP_UPDATE_ITEM, user,
                shop.getName(),
                itemName,
                user.getLimitedItemsPurchased()
                        .getOrDefault(itemName, 0L) == itemData.getLimit(),
                userItems.containsKey(itemName) && userItems.get(itemName) instanceof AbstractShopItem,
                event.isHoneyPriceSet() ? event.getHoneyPrice() : itemData.getHoneyPrice()
        );
    }

}
