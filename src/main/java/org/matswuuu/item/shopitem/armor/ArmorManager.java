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
import org.matswuuu.annotations.Manager;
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
public class ArmorManager implements ShopItemManager {
    ShopManager shopManager;
    ItemManager itemManager;

    public void equip(ShopItem item, User user) {
//        unequip(user);
//
//        user.getEquipment().put(getPart(), this);
//        user.updateCapacity();
//
//        val stats = user.getStats();
//        getStats().forEach((k, v) -> stats.replace(k, stats.get(k) + v));
    }

    public void unequip(ShopItem item, User user) {
//        if (!user.getEquipment().containsKey(getPart())) return;
//
//        ArmorItem armor = (ArmorItem) user.getEquipment().get(getPart());
//        user.setCapacity(user.getCapacity() - armor.getCapacity());
//
//        val stats = user.getStats();
//        getStats().forEach((k, v) -> stats.replace(k, stats.get(k) - v));
    }
}
