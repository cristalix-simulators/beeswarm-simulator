package org.matswuuu.item.shopitem;

import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShopItemManager {
    private final UserManager userManager;

    public void equip(User user) {};
    public void unequip(User user) {};

    public void buy(Player player) {
        val user = userManager.getUser(player);
        val items = user.getItems();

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
