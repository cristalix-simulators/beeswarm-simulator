package org.matswuuu.structures.singleshop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class SingleShopManager implements StructureManager, Listener {
    UserManager userManager;
    ItemManager itemManager;

    @EventHandler
    public void onPlayerPressStructure(PlayerPressStructureEvent event) {
        val player = event.getPlayer();
        val structure = event.getStructure();

        if (!(structure instanceof SingleShop shop)) return;

        User user = player.getBungeePlayer();
        val items = user.getItems();

        val item = itemManager.getItem(shop.getItem());
        val priceItem = itemManager.getItem(shop.getPriceItem());
        val amount = shop.getAmount();

        if (items.containsKey(item) && !shop.isMultiple()) {
            Anime.killboardMessage(player, "§cПредмет уже приобретен!");
            return;
        }

        if (items.get(priceItem) < amount) {
            Anime.killboardMessage(player, "§cУ Вас недостаточно предметов!");
            return;
        }

        Anime.killboardMessage(player, "§aВы приобрели предмет!");

        userManager.removeItem(user, priceItem, amount);
        items.put(item, 1);
    }
}
