package org.matswuuu.item.shopitem.armor;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.item.PlayerEquipShopItemEvent;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.ShopItemManager;
import org.matswuuu.shop.ShopManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ArmorManager implements Listener, ShopItemManager {
    ItemManager itemManager;

    @EventHandler
    public void onPlayerEquipShopItem(PlayerEquipShopItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof ArmorItem armor)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        unequip(item, user);

        val equipment = user.getEquipment();
        val part = item.getPart();
        equipment.put(part, item);

        user.setCapacity(user.getCapacity() + armor.getCapacity());

        val stats = user.getStats();
        val entries = armor.getStats().entrySet();
        for (val e : entries)
            stats.merge(e.getKey(), e.getValue(), Double::sum);
    }

    private void unequip(ShopItem item, User user) {
        val equipment = user.getEquipment();
        val part = item.getPart();

        if (!equipment.containsKey(part)) return;

        val armor = (ArmorItem) equipment.get(part);
        user.setCapacity(user.getCapacity() - armor.getCapacity());

        val stats = user.getStats();
        val entries = armor.getStats().entrySet();
        for (val e : entries)
            stats.merge(e.getKey(), -e.getValue(), Double::sum);
    }
}
