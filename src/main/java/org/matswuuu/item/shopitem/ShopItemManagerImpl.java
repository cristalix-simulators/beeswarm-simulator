package org.matswuuu.item.shopitem;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.shopitem.shop.ShopManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ShopItemManagerImpl implements ShopItemManager {
    UserManager userManager;
    ShopManager shopManager;

    @Override
    public void equip(ShopItem item, User user) {

    }

    @Override
    public void unequip(ShopItem item, User user) {

    }

    public void buy(Player player, ShopItem shopItem) {
        val user = userManager.getUser(player);
        val items = user.getItems();
        val price = shopItem.getPrice();
        val shopCost = shopItem.getShopCost();

        if (items.containsKey(shopItem)) {
            equip(user);
            Anime.killboardMessage(player, "§aВы экипировали предмет");
            return;
        }

        if (user.getHoney() < price) {
            Anime.killboardMessage(player, "§cНедостаточно мёда");
            return;
        }

        for (val entry : shopCost.entrySet()) {
            val item = entry.getKey();
            val amount = entry.getValue();

            if (!items.containsKey(item) || (items.get(item) < amount)) {
                Anime.killboardMessage(player, "§cНедостаточно предметов");
                return;
            }
        }

        Anime.killboardMessage(player, "§aВы купили предмет");

        user.setHoney(user.getHoney() - price);
        shopCost.forEach((item, amount) ->
                items.replace(item, items.get(item) - amount));
        user.getItems().put(shopItem, 1);

        equip(user);
    }
}
