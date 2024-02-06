package org.matswuuu.item.shopItem;

import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.Shop;
import org.matswuuu.item.Item;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.Map;

public interface ShopItem extends Item {
    Shop shop = null;
    long price = 0L;
    HashMap<Item, Integer> cost = new HashMap<>();

    default Shop getShop() {
        return shop;
    }

    default long getPrice() {
        return price;
    }

    default HashMap<Item, Integer> cost() {
        return cost;
    }

    void equip(User user);

    default void buy(User user) {
        Player player = user.getPlayer();
        HashMap<Item, Integer> items = user.getItems();
        Anime.close(player);

        if (items.containsKey(this)) {
            equip(user);
            return;
        }

        if (user.getHoney() < price) {
            Anime.killboardMessage(player, "§cНедостаточно мёда");
            return;
        }

        for (Map.Entry<Item, Integer> entry : cost.entrySet()) {
            Item item = entry.getKey();
            int amount = entry.getValue();

            if (!items.containsKey(item) || (items.get(item) < amount)) {
                Anime.killboardMessage(player, "§cНедостаточно предметов");
                return;
            }
        }

        Anime.killboardMessage(player, "§aВы купили предмет!");

        user.setHoney(user.getHoney() - price);
        cost.forEach((item, amount) -> items.replace(item, items.get(item) - amount));
        user.getItems().put(this, 1);

        equip(user);
    }
}
