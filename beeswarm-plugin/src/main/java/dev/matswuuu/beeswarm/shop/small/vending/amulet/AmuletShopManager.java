package dev.matswuuu.beeswarm.shop.small.vending.amulet;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.item.amulet.AmuletManager;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AmuletShopManager {

    UserRepository userRepository;
    ShopService shopService;
    AmuletManager amuletManager;

    @GenericEventHandler
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<AmuletShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var shop = event.getShop();
        var itemData = (SmallShopItemData) shop.getItemData();
        var userLimitedItems = user.getLimitedItemsPurchased();

        var itemName = itemData.getItemName();
        var json = amuletManager.getJson(itemName);
        var localizedName = json.has("localizedName") ?
                json.get("localizedName").getAsString() : itemName;

        ModTransferManager.get().send(ModTransferChannel.SMALL_SHOP_LOAD, user,
                shop.getName(),
                itemName,
                ItemUtil.getInventoryLocalizedName(localizedName),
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
        amuletManager.createAmulet(user, event.getItemName());
    }

}
