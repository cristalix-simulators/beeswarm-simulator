package dev.matswuuu.beeswarm.shop.handler.amulet;

import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.amulet.menu.AmuletStashMenu;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.shop.configuration.AmuletShop;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.handler.SingleShopHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletShopHandler<T extends Shop<?> & AmuletShop> extends SingleShopHandler<T> {

    BeeSwarmGamePlayerService playerService;
    AmuletService amuletService;
    AmuletStashMenu amuletStashMenu;

    public AmuletShopHandler(DescriptionService descriptionService,
                             MessageService messageService,
                             BeeSwarmGamePlayerService playerService,
                             AmuletService amuletService,
                             AmuletStashMenu amuletStashMenu) {
        super(descriptionService, messageService);
        this.playerService = playerService;
        this.amuletService = amuletService;
        this.amuletStashMenu = amuletStashMenu;
    }

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof AmuletShop;
    }

    @Override
    public void buy(User gamePlayer, T shop, ShopProduct product, long amount) {
        var amuletName = product.getItemName();
        if (!ShopService.validate(gamePlayer, product, amount)) return;

        var honeyPrice = product.getHoneyPrice();
        var itemPrice = product.getItemPrice();

        playerService.addHoney(gamePlayer, -honeyPrice * amount);
        playerService.addItems(gamePlayer, itemPrice, -1 * amount);
        amuletService.giveAmulet(gamePlayer, Map.of(amuletName, 1D));
        amuletStashMenu.open(gamePlayer);
    }

}
