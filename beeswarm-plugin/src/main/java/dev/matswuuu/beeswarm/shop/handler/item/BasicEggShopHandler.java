package dev.matswuuu.beeswarm.shop.handler.item;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.shop.ShopItemService;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.vending.BasicEggVendingShop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BasicEggShopHandler extends ItemSingleShopHandler<BasicEggVendingShop> {

    GuideService guideService;

    public BasicEggShopHandler(DescriptionService descriptionService,
                               MessageService messageService,
                               ItemService itemService,
                               ShopItemService shopItemService,
                               GuideService guideService) {
        super(descriptionService, messageService, itemService, shopItemService);
        this.guideService = guideService;
    }

    private long getPrice(User gamePlayer) {
        var limitedItemsPurchased = gamePlayer.getLimitedItemsPurchased();
        var totalBought = limitedItemsPurchased.getOrDefault(ItemName.BASIC_EGG, 0L);
        if (totalBought > 20) return 10_000_000;

        var base = 1000D;
        var price = base;

        for (var i = 0; i < totalBought - 1; i++) {
            price = 1.5 * price + base / (i + 1);
        }

        var stringPrice = Long.toString((long) price);
        return Long.parseLong(stringPrice.substring(0, 2) + "0".repeat(stringPrice.length() - 2));
    }

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof BasicEggVendingShop;
    }

    @Override
    public ShopProduct getProduct(User gamePlayer, BasicEggVendingShop shop, String productId) {
        return super.getProduct(gamePlayer, shop, productId)
                .customize(v -> v.setHoneyPrice(getPrice(gamePlayer)));
    }

    @Override
    public void open(User gamePlayer, BasicEggVendingShop shop) {
        var product = getProduct(gamePlayer, shop, shop.getItems().getFirst().getItemName());
        open(gamePlayer, shop.getName(), product);
    }

    @Override
    public void buy(User gamePlayer, BasicEggVendingShop shop, ShopProduct product, long amount) {
        if (shopItemService.buy(gamePlayer, product, amount)) {
            gamePlayer.getLimitedItemsPurchased().merge(ItemName.BASIC_EGG, 1L, Long::sum);
            guideService.completeRequirement(gamePlayer, "buy-egg", 1);
        }
    }
}
