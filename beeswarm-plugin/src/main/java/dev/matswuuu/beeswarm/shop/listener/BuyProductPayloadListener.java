package dev.matswuuu.beeswarm.shop.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.shop.BuyProductPayload;
import dev.matswuuu.beeswarm.shop.ShopMenu;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BuyProductPayloadListener implements PayloadListener<BuyProductPayload> {

    ShopService shopService;
    ShopMenu shopMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.SHOP_BUY;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onMessage(Player player, BuyProductPayload payload) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var shopName = payload.getShopName();
        var shop = shopService.getShop(shopName);
        if (shop == null) {
            log.error("VIOLATION. No shop found with name {} from player {}", shopName, gamePlayer.getId());
            return;
        }

        var handler = shopService.getShopHandler(shop);

        var productId = payload.getProductId();
        var product = handler.getProduct(gamePlayer, shop, productId);
        if (product == null) {
            log.error("VIOLATION. No product found with id {} from player {}", productId, gamePlayer.getId());
            return;
        }

        var amount = payload.getAmount();
        if (amount < product.getBasicAmount()) {
            log.error("VIOLATION. Impossible amount {} for {} from player {}", amount, productId, gamePlayer.getId());
            return;
        }

        handler.buy(gamePlayer, shop, product, amount);
        // Update
        shopMenu.open(gamePlayer, shop);
    }

}
