package org.matswuuu.item.shopitem.amulet;

import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.shop.single.UserBuySingleItemEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.amulet.AmuletManager;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class StarAmuletManager implements Manager {

    AmuletManager amuletManager;

    @EventHandler
    public void onUserBuyShopItem(UserBuySingleItemEvent event) {
//        if (!(event.getShop() instanceof PreviewStarAmulet amulet)) return;
//
//        val user = event.getUser();
//
//        amuletManager.createAmulet(amulet.getName(), user);
    }

}
