package org.matswuuu.item.shopitem;

import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.event.shop.UserBuyShopItemEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.Utils;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class ShopItemManager implements Manager {

    UserRepository userRepository;
    ItemManager itemManager;

    @EventHandler
    public void onUserBuyShopItemItem(UserBuyShopItemEvent event) {
        if (!(event.getItem() instanceof AbstractShopItem shopItem)) return;

        val user = event.getUser();
        val price = shopItem.getPrice();
        val shopCost = shopItem.getShopCost();
        val items = user.getItems();

        if (items.containsKey(shopItem)) {
            new UserEquipShopItemEvent(user, shopItem).callEvent();

            Utils.sendMessage(user, "beeswarm.shop.playerquipeditem");
            return;
        }

        if (user.getHoney() < price) {
            Utils.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        for (val entry : shopCost.entrySet()) {
            val item = itemManager.getItem(entry.getKey());
            val amount = entry.getValue();

            if (!items.containsKey(item) || (items.get(item) < amount)) {
                Utils.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        Utils.sendMessage(user, "beeswarm.singleshop.success");

        user.setHoney(user.getHoney() - price);
        for (val e : shopCost.entrySet())
            userRepository.changeItemAmount(user, itemManager.getItem(e.getKey()), e.getValue());

        user.getItems().put(shopItem, 1);

        new UserEquipShopItemEvent(user, shopItem).callEvent();
    }

}
