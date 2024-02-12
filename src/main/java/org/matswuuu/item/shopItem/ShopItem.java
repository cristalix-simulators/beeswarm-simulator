package org.matswuuu.item.shopItem;

import me.func.mod.Anime;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.Shop;
import org.matswuuu.item.Item;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.Map;

public interface ShopItem extends Item {
    Shop shop = null;
    Location location = null;
    long price = 0;
    HashMap<Item, Integer> cost = new HashMap<>();
    HashMap<Stats, Double> stats = new HashMap<>();

    default Shop getShop() {
        return shop;
    }
    default Location getLocation() {
        return location;
    }

    default long getPrice() {
        return price;
    }

    default HashMap<Item, Integer> getCost() {
        return cost;
    }

    default HashMap<Stats, Double> getStats() {
        return stats;
    }

    void equip(User user);
    void unequip(User user);

    default void buy(User user) {
        Player player = user.getPlayer();
        HashMap<Item, Integer> items = user.getItems();

        if (items.containsKey(this)) {
            equip(user);
            Anime.killboardMessage(player, "§aВы экипировали предмет");
            return;
        }

        if (user.getHoney() < this.getPrice()) {
            Anime.killboardMessage(player, "§cНедостаточно мёда");
            return;
        }

        for (Map.Entry<Item, Integer> entry : this.getCost().entrySet()) {
            Item item = entry.getKey();
            int amount = entry.getValue();

            if (!items.containsKey(item) || (items.get(item) < amount)) {
                Anime.killboardMessage(player, "§cНедостаточно предметов");
                return;
            }
        }

        Anime.killboardMessage(player, "§aВы купили предмет");

        user.setHoney(user.getHoney() - getPrice());
        getCost().forEach((item, amount) -> items.replace(item, items.get(item) - amount));
        user.getItems().put(this, 1);

        equip(user);
    }
}
