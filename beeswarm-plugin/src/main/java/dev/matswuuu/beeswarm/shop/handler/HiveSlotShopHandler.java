package dev.matswuuu.beeswarm.shop.handler;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.HiveSlotShop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotShopHandler extends SingleShopHandler<HiveSlotShop> {

    BeeSwarmGamePlayerService playerService;
    HiveSlotService hiveSlotService;

    public HiveSlotShopHandler(DescriptionService descriptionService,
                               MessageService messageService,
                               BeeSwarmGamePlayerService playerService,
                               HiveSlotService hiveSlotService) {
        super(descriptionService, messageService);
        this.playerService = playerService;
        this.hiveSlotService = hiveSlotService;
    }

    private long getPrice(User gamePlayer, HiveSlotShop shop) {
        var index = gamePlayer.getBees().size() - 25;
        return index == 25 ? -1 : shop.getPrices()[index];
    }

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof HiveSlotShop;
    }

    @Override
    public ShopProduct getProduct(User gamePlayer, HiveSlotShop shop, String productId) {
        return super.getProduct(gamePlayer, shop, productId)
                .customize(v -> v.setHoneyPrice(getPrice(gamePlayer, shop)));
    }

    @Override
    public void open(User gamePlayer, HiveSlotShop shop) {
        var product = getProduct(gamePlayer, shop, shop.getItems().getFirst().getItemName());
        open(gamePlayer, shop.getName(), product);
    }

    @Override
    public void buy(User gamePlayer, HiveSlotShop shop, ShopProduct product, long amount) {
        if (!ShopService.validateEnoughHoney(gamePlayer, product, amount)) return;

        gamePlayer.getLimitedItemsPurchased().merge(product.getItemName(), 1L, Long::sum);
        playerService.addHoney(gamePlayer, -product.getHoneyPrice());
        hiveSlotService.createNewSlot(gamePlayer, gamePlayer.getBees().size());
    }

}
