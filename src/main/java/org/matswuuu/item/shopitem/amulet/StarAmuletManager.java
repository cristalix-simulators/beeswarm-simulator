package org.matswuuu.item.shopitem.amulet;

import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.shop.UserBuyShopItemEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.amulet.AmuletManager;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class StarAmuletManager implements Manager {

    AmuletManager amuletManager;

    @EventHandler
    public void onUserBuyShopItem(UserBuyShopItemEvent event) {
//        if (!(event.getShop() instanceof PreviewStarAmulet amulet)) return;
//
//        val user = event.getUser();
//
//        amuletManager.createAmulet(amulet.getName(), user);
    }

}
