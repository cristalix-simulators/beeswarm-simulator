package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.shop.configuration.zone.amulet.star.StarAmuletShop;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.I18n;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class StarAmuletShopManager {

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<StarAmuletShop> event) {
        var gamePlayer = event.getGamePlayer();
        var required = event.getShop().getGiftedBees();
        var playerGiftedBees = gamePlayer.getBees().stream()
                .filter(bee -> bee != null && bee.isGifted())
                .count();

        if (playerGiftedBees < required) {
            event.setCancelled(true);
            I18n.sendTranslatableMessage(gamePlayer, I18N.BEESWARM_CHAT_SHOP_AMULET_STAR_NOT_ENOUGH_BEES, required);
        }
    }

}
