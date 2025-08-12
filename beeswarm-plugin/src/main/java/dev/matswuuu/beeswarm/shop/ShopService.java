package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.item.EquipableItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.product.Product;
import dev.matswuuu.beeswarm.shop.configurer.ShopConfigurer;
import dev.matswuuu.beeswarm.stat.Stative;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import gg.cristalix.wada.color.palette.Palette;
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
    GuideService guideService;
    Map<String, Shop<?>> shops;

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
    public <T extends Shop<?>> T getShop(String shopName, Class<T> shopClass) {
        return (T) shops.get(shopName);
    }

    public Shop<?> getShop(String shopName) {
        return getShop(shopName, Shop.class);
    }

    @SuppressWarnings("unchecked")
    public <T extends Shop<?>> Collection<T> getShops(Class<T> shopClass) {
        return (Collection<T>) shops.values().stream()
                .filter(shopClass::isInstance)
                .toList();
    }

    @MessageHandler(MessageChannel.SHOP_BUY)
    public void onUserBuyItem(@Sender User user, String shopName,
                              String itemName, long amount) {
        var shop = getShop(shopName);
        if (amount < 1) {
            log.warn("Tried to buy lower amount than possible. Probably cheater {}", user.getId());
            return;
        }
        new UserBuyShopItemEvent<>(user, shop, itemName, amount).callEvent();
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
                            userItems.get(name).getAmount() >= e.getValue() * amount;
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
        var gamePlayer = event.getGamePlayer();
        var itemName = event.getItemName();
        var userItems = gamePlayer.getItems();

        if (Stative.class.isAssignableFrom(itemService.getItemClass(itemName)) &&
                userItems.containsKey(itemName)) {
            var shopItem = (Stative) userItems.get(itemName);

            if (shopItem instanceof EquipableItem equipableItem) {
                var equippedItem = gamePlayer.getEquipment().get(equipableItem.getPart());
                if (shopItem.equals(equippedItem)) return;
            }

            new StativeEquippedEvent<>(gamePlayer, shopItem).callEvent();
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.EQUIP_ITEM, itemName, 1).callEvent();

            MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT, "beeswarm.shop.playerquipeditem");
            log.info("{} equipped {}", gamePlayer.getId(), itemName);

            if (gamePlayer.getGuideState().getIndex() == 4) {
                guideService.progress(gamePlayer, 0, 1);
            }

            return;
        }

        var amount = event.getAmount();
        var itemData = event.getShop().getItem(itemName);
        if (!validateLimitNotReached(gamePlayer, itemData)) return;
        if (!validateEnoughHoney(gamePlayer, itemData, amount)) return;
        if (!validateEnoughItems(gamePlayer, itemData, amount)) return;

        var basicAmount = itemData.getBasicAmount();
        if (itemData.getLimit() != -1) {
            gamePlayer.getLimitedItemsPurchased().merge(itemName, amount, Long::sum);
        }

        gamePlayer.setHoney(gamePlayer.getHoney() - (double) (itemData.getHoneyPrice() * amount));
        userRepository.changeItemAmount(gamePlayer, itemData.getItemPrice(), -1 * amount);
        var purchasedItem = userRepository.changeItemAmount(gamePlayer, itemName, amount * basicAmount);

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.BUY_ITEM, itemName, amount).callEvent();
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.EQUIP_ITEM, itemName, 1).callEvent();

        MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT, I18N.BEESWARM_SUCCESS);
        log.info("{} bought {}:{}", gamePlayer.getId(), itemName, amount);

        if (gamePlayer.getGuideState().getIndex() == 4) {
            guideService.progress(gamePlayer, 0, 1);
        }

        if (purchasedItem instanceof Stative shopItem) {
            new StativeEquippedEvent<>(gamePlayer, shopItem).callEvent();
        }
    }

}
