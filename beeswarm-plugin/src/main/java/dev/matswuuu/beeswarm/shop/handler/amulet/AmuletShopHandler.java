package dev.matswuuu.beeswarm.shop.handler.amulet;

import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.shop.configuration.AmuletShop;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.handler.SingleShopHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletShopHandler<T extends Shop<?> & AmuletShop> extends SingleShopHandler<T> {

    BeeSwarmGamePlayerService playerService;
    AmuletService amuletService;
    ItemService itemService;

    public AmuletShopHandler(DescriptionService descriptionService,
                             MessageService messageService,
                             BeeSwarmGamePlayerService playerService,
                             AmuletService amuletService,
                             ItemService itemService) {
        super(descriptionService, messageService);
        this.playerService = playerService;
        this.amuletService = amuletService;
        this.itemService = itemService;
    }

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof AmuletShop;
    }

    @Override
    public void buy(User gamePlayer, T shop, ShopProduct product, long amount) {
        var amuletName = product.getItemName();
        if (!ShopService.validate(gamePlayer, product, amount)) return;
        if (!validateEnoughCapacity(gamePlayer, amount)) return;

        var honeyPrice = product.getHoneyPrice();
        var itemPrice = product.getItemPrice();

        playerService.addHoney(gamePlayer, -honeyPrice * amount);
        playerService.addItems(gamePlayer, itemPrice, -1 * amount);
        amuletService.giveAmulet(gamePlayer, Map.of(amuletName, 1D));
    }

    private boolean validateEnoughCapacity(User gamePlayer, long amount) {
        var limit = itemService.getLimit(gamePlayer, Amulet.class);
        if (limit == Long.MAX_VALUE) return true;

        var total = gamePlayer.getItems(Amulet.class).values().stream()
                .mapToLong(Amulet::getAmount)
                .sum();
        if (total + amount <= limit) return true;

        MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_ITEM_LIMIT_REACHED,
                I18N.BEESWARM_ITEM_LIMIT_AMULET, limit);
        return false;
    }

}
