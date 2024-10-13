package dev.matswuuu.beeswarm.shop.small;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserRequestShopItemUpdateEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SmallShopManager {

    ItemService itemService;
    ShopService shopService;

    @GenericEventHandler
    public void onUserPreOpenShop(UserPreOpenShopEvent<AbstractSmallShop<?>> event) {
        var user = event.getGamePlayer();
        var shop = event.getShop();

        if (ObjectUtils.countNotNull(user.getBees()) >= shop.getBeesRequired()) {
            ModTransferManager.get().send(
                    ModTransferChannel.SMALL_SHOP_PRE_OPEN, user, shop.getName());
        }
    }

    @MessageHandler(ModTransferChannel.SMALL_SHOP_REQUEST_LOAD)
    public void onUserRequestSmallShopLoad(@Sender User user, String shopName) {
        var shop = shopService.getShop(shopName, AbstractSmallShop.class);
        new UserRequestSmallShopLoadEvent<>(user, shop).callEvent();
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<AbstractSmallShop<?>> event) {
        var shop = event.getShop();
        var itemData = (SmallShopItemData) shop.getItemData();

        if (!event.isDataSet()) {
            event.setHoneyPrice(itemData.getHoneyPrice())
                    .setItemPrice(itemData.getItemPrice());
        }

        var user = event.getGamePlayer();
        var userItems = user.getItems();
        var userLimitedItems = user.getLimitedItemsPurchased();

        var itemName = itemData.getItemName();
        var json = itemService.getJson(itemName);
        var localizedName = json.has("localizedName") ?
                json.get("localizedName").getAsString() : itemName;

        ModTransferManager.get().send(ModTransferChannel.SMALL_SHOP_LOAD, user,
                shop.getName(),
                itemName,
                ItemUtil.getInventoryLocalizedName(localizedName),
                event.getHoneyPrice(),
                event.getItemPrice(),
                userLimitedItems.getOrDefault(itemName, 0L) == itemData.getLimit(),
                itemData.getAmounts(),
                itemData.getBasicAmount(),
                userItems.containsKey(itemName) && userItems.get(itemName) instanceof AbstractShopItem
        );
    }

    @MessageHandler(ModTransferChannel.SMALL_SHOP_REQUEST_UPDATE_ITEM)
    public void onRequestUpdateItem(@Sender User user, String shopName) {
        new UserRequestShopItemUpdateEvent<>(user, shopService.getShop(shopName)).callEvent();
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserRequestUpdateItem(UserRequestShopItemUpdateEvent<AbstractSmallShop<?>> event) {
        var user = event.getGamePlayer();
        var userItems = user.getItems();
        var shop = event.getShop();
        var itemData = shop.getItemData();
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
