package dev.matswuuu.beeswarm.shop.handler.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.amulet.AmuletService;
import dev.matswuuu.beeswarm.amulet.menu.AmuletStashMenu;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.shop.configuration.zone.StarAmuletShop;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.handler.SingleShopHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
public class StarAmuletShopHandler extends AmuletShopHandler<StarAmuletShop> {

    public StarAmuletShopHandler(DescriptionService descriptionService,
                                 MessageService messageService,
                                 BeeSwarmGamePlayerService playerService,
                                 AmuletService amuletService,
                                 AmuletStashMenu amuletStashMenu) {
        super(descriptionService, messageService, playerService, amuletService, amuletStashMenu);
    }

    @Override
    public boolean supports(Shop<?> shop) {
        return shop instanceof StarAmuletShop;
    }

    @Override
    public void open(User gamePlayer, StarAmuletShop shop) {
        var required = shop.getGiftedBees();
        var playerGiftedBees = gamePlayer.getBees().stream()
                .filter(bee -> bee != null && bee.isGifted())
                .count();
        if (playerGiftedBees < required) {
            I18n.sendTranslatableMessage(gamePlayer, I18N.BEESWARM_CHAT_SHOP_AMULET_STAR_NOT_ENOUGH_BEES, required);
            return;
        }

        open(gamePlayer, shop);
    }

}
