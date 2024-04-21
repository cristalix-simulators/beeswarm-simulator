package org.matswuuu.structures.singleshop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.shop.PlayerSingleShopBuyEvent;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.item.ItemManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SingleShopManagerImpl implements Listener {
    @Inject
    public SingleShopManagerImpl() {
        ModTransfer.registerChannel("bss:singleshop_buy", (p, data) -> {
            val name = data.readString();
            new PlayerSingleShopBuyEvent(p, name).callEvent();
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
