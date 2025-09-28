package dev.matswuuu.beeswarm.shop.handler.item;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.shop.ShopItemService;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.handler.SingleShopHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ItemSingleShopHandler<T extends Shop<?>> extends SingleShopHandler<T> {

    ItemService itemService;
    ShopItemService shopItemService;

    public ItemSingleShopHandler(DescriptionService descriptionService,
                                 MessageService messageService,
                                 ItemService itemService,
                                 ShopItemService shopItemService) {
        super(descriptionService, messageService);
        this.itemService = itemService;
        this.shopItemService = shopItemService;
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public boolean supports(Shop<?> shop) {
        var products = shop.getItems();
        if (products.size() > 1) return false;
        return itemService.itemExists(products.getFirst().getItemName());
    }

    @Override
    public void buy(User gamePlayer, T shop, ShopProduct product, long amount) {
        shopItemService.buy(gamePlayer, product, amount);
    }

}
