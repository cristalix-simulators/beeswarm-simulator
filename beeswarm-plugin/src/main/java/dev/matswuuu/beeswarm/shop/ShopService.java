package dev.matswuuu.beeswarm.shop;

import com.google.common.base.Predicates;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.shop.large.LargeShop;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Autowired, @Lazy})
public class ShopService {

    ItemService itemService;
    UserRepository userRepository;
    Map<String, AbstractShop> shops;

    @SuppressWarnings("unchecked")
    public <T extends AbstractShop> T getShop(String shopName, Class<T> shopClass) {
        return (T) shops.get(shopName);
    }

    public AbstractShop getShop(String shopName) {
        return getShop(shopName, AbstractShop.class);
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractShop> Collection<T> getShops(Class<T> shopClass) {
        return (Collection<T>) shops.values().stream()
                .filter(shopClass::isInstance)
                .toList();
    }

    @MessageHandler(ModTransferChannel.SHOP_BUY)
    public void onUserBuyItem(@Sender User user, String shopName,
                              String itemName, long amount) {
        new UserBuyShopItemEvent<>(user, getShop(shopName), itemName, amount).callEvent();
    }

    public boolean validateLimitNotReached(User user, AbstractShopItemData itemData) {
        var itemName = itemData.getItemName();
        var userLimitedItems = user.getLimitedItemsPurchased();
        if (userLimitedItems.containsKey(itemName) &&
                userLimitedItems.get(itemName) == itemData.getLimit()) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return false;
        }

        return true;
    }

    public boolean validateEnoughHoney(User user, AbstractShopItemData itemData) {
        var honeyPrice = itemData.getHoneyPrice();
        if (user.getHoney() < honeyPrice) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return false;
        }

        return true;
    }

    public boolean validateEnoughItems(User user, AbstractShopItemData itemData) {
        var userItems = user.getItems();
        var itemPrice = itemData.getItemPrice();
        var isEnoughItems = itemPrice.entrySet().stream()
                .allMatch(e -> {
                    var name = e.getKey();
                    return userItems.containsKey(name) &&
                            userItems.get(name).getAmount() >= e.getValue();
                });
        if (!isEnoughItems) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_SINGLESHOP_NOTENOUGHITEMS);
            return false;
        }

        return true;
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserBuyShopItemEvent(UserBuyShopItemEvent<?> event) {
        var user = event.getGamePlayer();
        var itemName = event.getItemName();
        var userItems = user.getItems();

        if (AbstractShopItem.class.isAssignableFrom(itemService.getItemClass(itemName)) &&
                userItems.containsKey(itemName)) {
            new UserEquipShopItemEvent<>(user, (AbstractShopItem) userItems.get(itemName)).callEvent();
            MessageUtil.sendMessage(user, "beeswarm.shop.playerquipeditem");
            return;
        }

        var itemData = event.getShop().getItem(itemName);
        if (!validateLimitNotReached(user, itemData)) return;
        if (!validateEnoughHoney(user, itemData)) return;
        if (!validateEnoughItems(user, itemData)) return;

        var amount = event.getAmount();
        var basicAmount = itemData.getBasicAmount();
        user.getLimitedItemsPurchased().merge(itemName, amount, Long::sum);

        user.setHoney(user.getHoney() - (double) (itemData.getHoneyPrice() * amount) / basicAmount);
        userRepository.changeItemAmount(user, itemData.getItemPrice(), -1 * amount / basicAmount);
        var purchasedItem = userRepository.changeItemAmount(user, itemName, amount);

        MessageUtil.sendMessage(user, I18N.BEESWARM_SUCCESS);
        log.info("{} bought {}:{}", user.getId(), itemName, amount);

        if (purchasedItem instanceof AbstractShopItem shopItem)
            new UserEquipShopItemEvent<>(user, shopItem).callEvent();
    }

}
