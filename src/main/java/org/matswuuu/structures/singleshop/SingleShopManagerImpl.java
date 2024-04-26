package org.matswuuu.structures.singleshop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.Listener;
import org.matswuuu.event.shop.UserSingleShopBuyEvent;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SingleShopManagerImpl implements Listener {

    @Inject
    public SingleShopManagerImpl() {
        UserModTransfer.registerUserChannel("bss:singleshop_buy", (u, data) -> {
            val name = data.readString();
            new UserSingleShopBuyEvent(u, name).callEvent();
        });
    }

//    @EventHandler
//    public void onPlayerPressStructure(PlayerPressStructureEvent event) {
//        if (!(event.getStructure() instanceof SingleShop shop)) return;
//
//        val player = event.getPlayer();
//        User user = player.getBungeePlayer();
//        val items = user.getItems();
//
//        val item = itemManager.getItem(shop.getItem());
//        val priceItem = itemManager.getItem(shop.getPriceItem());
//        val amount = shop.getAmount();
//
//        if (items.containsKey(item) && !shop.isMultiple()) {
//            Anime.killboardMessage(player, "beeswarm.singleshop.itemalreadypurchased");
//            return;
//        }
//
//        if (items.get(priceItem) < amount) {
//            Anime.killboardMessage(player, "beeswarm.singleshop.notenoughitems!");
//            return;
//        }
//
//        Anime.killboardMessage(player, "beeswarm.singleshop.success");
//
//        user.changeItemAmount(priceItem, -amount);
//        items.put(item, 1);
//    }

}
