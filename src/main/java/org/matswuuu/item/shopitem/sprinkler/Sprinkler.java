package org.matswuuu.item.shopitem.sprinkler;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.field.Field;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.shop.Shop;
import org.matswuuu.user.Badge;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends ShopItem {
    static String shop = "sprinkler";

    int count;
    int radius;
    int power;
    int rate;
    Badge badge;
    Material material;

    public Sprinkler(String name, String localizedName, String description, String wordDescription,
                     long price, int[] loc, int count, int radius, int power,
                     int rate, Badge badge, Material material) {
        super(name, localizedName, description, wordDescription, shop, price, loc,
                new HashMap<>(), new EnumMap<>(Stats.class));
        this.count = count;
        this.radius = radius;
        this.power = power;
        this.rate = rate;
        this.badge = badge;
        this.material = material;
    }
}
