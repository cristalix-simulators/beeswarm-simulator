package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.product.Product;
import dev.matswuuu.beeswarm.shop.configurer.ShopConfigurer;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import jakarta.annotation.PostConstruct;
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

    Collection<ShopConfigurer<?>> configurers;

    ItemService itemService;
    UserRepository userRepository;
    Map<String, Shop> shops;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @PostConstruct
    public void init() {
        for (var shop : shops.values()) {
            for (var configurer : configurers) {
                if (!configurer.supports(shop)) continue;
                ((ShopConfigurer) configurer).configure(shop);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends Shop> T getShop(String shopName, Class<T> shopClass) {
        return (T) shops.get(shopName);
    }

    public Shop getShop(String shopName) {
        return getShop(shopName, Shop.class);
    }

    @SuppressWarnings("unchecked")
    public <T extends Shop> Collection<T> getShops(Class<T> shopClass) {
        return (Collection<T>) shops.values().stream()
                .filter(shopClass::isInstance)
                .toList();
    }

    @MessageHandler(ModTransferChannel.SHOP_BUY)
    public void onUserBuyItem(@Sender User user, String shopName,
                              String itemName, long amount) {
        if (amount < 1) return;
        new UserBuyShopItemEvent<>(user, getShop(shopName), itemName, amount).callEvent();
    }

    public boolean validateLimitNotReached(User user, Product itemData) {
        var itemName = itemData.getItemName();
        var userLimitedItems = user.getLimitedItemsPurchased();
        if (userLimitedItems.containsKey(itemName) &&
                userLimitedItems.get(itemName) == itemData.getLimit()) {
            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
            return false;
        }

        return true;
    }

    public boolean validateEnoughHoney(User user, Product itemData,
                                       long amount) {
        if (user.getHoney() < itemData.getHoneyPrice() * amount) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return false;
        } else {
            return true;
        }
    }

    public boolean validateEnoughItems(User user, Product itemData,
                                       long amount) {
        var userItems = user.getItems();
        var isEnoughItems = itemData.getItemPrice().entrySet().stream()
                .allMatch(e -> {
                    var name = e.getKey();
                    return userItems.containsKey(name) &&
                            userItems.get(name).getAmount() >= e.getValue() * amount / itemData.getBasicAmount();
                });
        if (isEnoughItems) {
            return true;
        } else {
            MessageUtil.sendMessage(user, I18N.BEESWARM_SINGLESHOP_NOTENOUGHITEMS);
            return false;
        }
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserBuyShopItemEvent(UserBuyShopItemEvent<?> event) {
        var user = event.getGamePlayer();
        var itemName = event.getItemName();
        var userItems = user.getItems();

        if (AbstractShopItem.class.isAssignableFrom(itemService.getItemClass(itemName)) &&
                userItems.containsKey(itemName)) {
            var shopItem = (AbstractShopItem) userItems.get(itemName);
            var previousItem = user.getEquipment().get(shopItem.getPart());

            new UserEquipShopItemEvent<>(user, shopItem, previousItem).callEvent();
            MessageUtil.sendMessage(user, "beeswarm.shop.playerquipeditem");
            return;
        }

        var amount = event.getAmount();
        var itemData = event.getShop().getItem(itemName);
        if (!validateLimitNotReached(user, itemData)) return;
        if (!validateEnoughHoney(user, itemData, amount)) return;
        if (!validateEnoughItems(user, itemData, amount)) return;

        var basicAmount = itemData.getBasicAmount();
        if (itemData.getLimit() != -1)
            user.getLimitedItemsPurchased().merge(itemName, amount, Long::sum);

        user.setHoney(user.getHoney() - (double) (itemData.getHoneyPrice() * amount) / basicAmount);
        userRepository.changeItemAmount(user, itemData.getItemPrice(), -1 * amount / basicAmount);
        var purchasedItem = userRepository.changeItemAmount(user, itemName, amount);

        MessageUtil.sendMessage(user, I18N.BEESWARM_SUCCESS);
        log.info("{} bought {}:{}", user.getId(), itemName, amount);

        if (purchasedItem instanceof AbstractShopItem shopItem) {
            var previousItem = user.getEquipment().get(shopItem.getPart());
            new UserEquipShopItemEvent<>(user, shopItem, previousItem).callEvent();
        }
    }

}
