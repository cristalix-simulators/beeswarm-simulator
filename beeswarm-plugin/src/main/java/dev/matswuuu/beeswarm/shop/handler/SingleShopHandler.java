package dev.matswuuu.beeswarm.shop.handler;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.payload.shop.OpenSingleShopMenuPayload;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public abstract class SingleShopHandler<T extends Shop<?>> implements ShopHandler<T> {

    DescriptionService descriptionService;
    MessageService messageService;

    @Override
    public void open(User gamePlayer, T shop) {
        var product = getProduct(gamePlayer, shop, shop.getItems().getFirst().getItemName());
        open(gamePlayer, shop.getName(), product);
    }

    public void open(User gamePlayer, String shopName, ShopProduct product) {
        var itemName = product.getItemName();
        var payload = OpenSingleShopMenuPayload.builder()
                .shopName(shopName)
                .product(product.customize(v -> v.setCharacteristics(descriptionService.getListJsonDescription(itemName))))
                .playerItems(gamePlayer.getItems(item -> item instanceof Inventoriable))
                .playerHoney(gamePlayer.getHoney())
                .limitReached(gamePlayer.isLimitReached(itemName, product.getLimit()))
                .build();
        messageService.send(gamePlayer.getPlayer(), MessageChannel.SINGLE_SHOP_OPEN,
                payload, JsonMessageSerializer.class);
    }

}
