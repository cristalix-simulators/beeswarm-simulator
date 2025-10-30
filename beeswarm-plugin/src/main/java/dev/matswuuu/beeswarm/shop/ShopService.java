package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.I18N;
//import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.shop.handler.ShopHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.guide.GuideService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Lazy)
@SuppressWarnings({"unchecked", "rawtypes"})
public class ShopService {

    List<ShopHandler> handlers;
    Map<String, Shop<?>> shops;

    public static boolean validateLimitNotReached(User gamePlayer, ShopProduct product) {
        var itemName = product.getItemName();
        if (gamePlayer.isLimitReached(itemName, product.getLimit())) {
            MessageUtil.sendMessage(gamePlayer, "beeswarm.shop.limit");
            return false;
        } else {
            return true;
        }
    }

    public static boolean validateEnoughHoney(User gamePlayer, ShopProduct product, long amount) {
        if (gamePlayer.getHoney() < product.getHoneyPrice() * amount) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return false;
        } else {
            return true;
        }
    }

    public static boolean validateEnoughItems(User user, ShopProduct itemData, long amount) {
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

    public static boolean validate(User gamePlayer, ShopProduct product, long amount) {
        if (!validateLimitNotReached(gamePlayer, product)) return false;
        if (!validateEnoughHoney(gamePlayer, product, amount)) return false;
        return validateEnoughItems(gamePlayer, product, amount);
    }

    public <T extends Shop<?>> T getShop(String shopName) {
        return (T) shops.get(shopName);
    }

    public ShopHandler getShopHandler(Shop<?> shop) {
        return handlers.stream()
                .filter(handler -> handler.supports(shop))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No handler found for %s".formatted(shop.getClass())));
    }

    public ShopProduct getUniqueProduct(String id) {
        for (var shop : shops.values()) {
            var product = shop.getProduct(id);
            if (product != null) return product;
        }

        return null;
    }

}
