package org.matswuuu.structures.singleshop.amuletshop.item;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.amulet.AmuletManager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class AmuletShopManager implements Listener {

    ItemManager itemManager;
    AmuletManager amuletManager;

    @EventHandler
    public void onUserPressStructure(UserPressStructureEvent event) {
        if (!(event.getStructure() instanceof AmuletShop shop)) return;

        val user = event.getUser();
        val items = user.getItems();

        val priceItem = itemManager.getItem(shop.getPriceItem());
        val amount = shop.getAmount();

        if (items.get(priceItem) < amount) {
            Utils.sendMessage(user, "beeswarm.singleshop.notenoughitems");
            return;
        }

        user.changeItemAmount(priceItem, -amount);
        amuletManager.createAmulet(shop.getItem(),  user);
    }

}
