package org.matswuuu.structures.singleshop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.shop.UserSingleShopBuyEvent;
import org.matswuuu.utils.UserModTransfer;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class SingleShopManagerImpl implements InitializableManager {

    @Override
    public void initialize() {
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
