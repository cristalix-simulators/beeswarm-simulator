package org.matswuuu.item.shopItem.armor;

import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.PlayerConsumer;
import org.matswuuu.field.Field;
import org.matswuuu.item.shopItem.Shop;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.structures.Worlds;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.function.Consumer;

@Getter
public enum Boots implements Armor {
    BASIC_BOOTS("Обычные ботинки", "Собирает пыльцу, когда Вы идете по цветам",
            Shop.NOOB_SHOP, 4_400, 0,
            new HashMap<Stats, Double>(){{
                put(Stats.MOVE_SPEED, 0.05);
                put(Stats.MOVEMENT_COLLECTION, 2.0);
            }},
            new HashMap<Item, Integer>(){{
                put(Treat.SUNFLOWER_SEED, 3);
                put(Treat.BLUEBERRY, 3);
            }}, -20, 101, 19, 180
    )
    ;

    @PlayerConsumer
    public static final Consumer<Player> playerConsumer = player -> {
        val loc = player.getLocation().clone().subtract(0, 1,0);
        val fb = Field.getBlock(loc.getBlock());
        if ((fb == null) || (fb.getBlock().getType() != Material.WOOL)) return;

        val user = User.getUser(player);
        if (!user.getEquipment().containsKey(User.Equipment.BOOTS)) return;

        fb.decrease();
        user.addPollen(fb, user.getStats().get(Stats.MOVEMENT_COLLECTION));
    };

    private final String name;
    private final String description;
    private final Shop shop;
    private final long price;
    private final long capacity;
    private final HashMap<Item, Integer> cost;
    private final HashMap<Stats, Double> stats;
    private final Location location; // локация для показа предмета

    private final User.Equipment part = User.Equipment.BOOTS;

    Boots(String name, String description, Shop shop, long price, long capacity, HashMap<Stats, Double> stats,
          HashMap<Item, Integer> cost, int x, int y, int z, int yaw) {
        this.name = name;
        this.description = description;
        this.shop = shop;
        this.price = price;
        this.capacity = capacity;
        this.stats = stats;
        this.cost = cost;

        location = new Location(shop.getWorlds().getWorld(), x - 0.5, y, z - 0.5, yaw, 0);

        shop.getItems().add(this);
        items.add(this);
    }
}
