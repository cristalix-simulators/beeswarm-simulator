package dev.matswuuu.beeswarm.shop.handler;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.payload.shop.OpenMultipleShopMenuPayload;
import dev.matswuuu.beeswarm.shop.ShopItemService;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MultipleShopHandler implements ShopHandler<Shop<?>> {

    DescriptionService descriptionService;
    MessageService messageService;
    ItemService itemService;
    ShopItemService shopItemService;

    @Override
    public boolean supports(Shop<?> shop) {
        return shop.getItems().size() > 1;
    }

    @Override
    public void open(User gamePlayer, Shop<?> shop) {
        var products = new ArrayList<ShopProduct>();
        var limitMap = new HashMap<String, Boolean>();
        for (var product : shop.getItems()) {
            var itemName = product.getItemName();
            var item = itemService.itemExists(itemName) ?
                    itemService.deserializeItem(itemName) : null;
            product = product.customize(v -> {
                v.setCharacteristics(descriptionService.getListJsonDescription(itemName));
                if (item instanceof EquipableItem equipableItem) {
                    v.setCategory(equipableItem.getPart().name().toLowerCase());
                } else {
                   v.setCategory("");
                }
            });
            limitMap.put(itemName, gamePlayer.isLimitReached(itemName, product.getLimit()));
            products.add(product);
        }

        var payload = OpenMultipleShopMenuPayload.builder()
                .shopName(shop.getName())
                .products(products)
                .playerItems(gamePlayer.getItems(item -> item instanceof Inventoriable))
                .playerHoney(gamePlayer.getHoney())
                .limitMap(limitMap)
                .build();
        messageService.send(gamePlayer.getPlayer(), MessageChannel.MULTIPLE_SHOP_OPEN,
                payload, JsonMessageSerializer.class);
    }

    @Override
    public void buy(User gamePlayer, Shop<?> shop, ShopProduct product, long amount) {
        shopItemService.buy(gamePlayer, product, amount);
    }

}
