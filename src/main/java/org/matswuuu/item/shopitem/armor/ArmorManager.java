package org.matswuuu.item.shopitem.armor;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.matswuuu.annotations.Manager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.ShopItemManager;
import org.matswuuu.item.shopitem.shop.ShopManager;
import org.matswuuu.user.User;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.HashMap;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ArmorManager implements ShopItemManager {
    ShopManager shopManager;

    @Override
    public void equip(ShopItem item, User user) {
        unequip(user);

        user.getEquipment().put(getPart(), this);
        user.updateCapacity();

        val stats = user.getStats();
        getStats().forEach((k, v) -> stats.replace(k, stats.get(k) + v));
    }

    @Override
    public void unequip(ShopItem item, User user) {
        if (!user.getEquipment().containsKey(getPart())) return;

        ArmorItem armor = (ArmorItem) user.getEquipment().get(getPart());
        user.setCapacity(user.getCapacity() - armor.getCapacity());

        val stats = user.getStats();
        getStats().forEach((k, v) -> stats.replace(k, stats.get(k) - v));
    }

    public class Deserializer implements JsonDeserializer<ArmorItem> {
        @Override
        public ArmorItem deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();
            val shop = shopManager.getShop(
                    jsonObject.get("shop").getAsString());
            val price = jsonObject.get("price").getAsInt();
            val capacity = jsonObject.get("capacity").getAsInt();
            int[] l = context.deserialize(jsonObject.get("capacity"), int[].class);
            val loc = new Location(shop.getWorld().getWorld(), l[0], l[1], l[2]);

            val buffs = new EnumMap<AbstractItem, Integer>();
            val costJson = jsonObject.get("cost").getAsJsonObject();
            for (val item : costJson.entrySet())
                cost.put(itemManager.getItem(item.getKey()), item.getValue().getAsInt());

            val cost = new HashMap<AbstractItem, Integer>();
            val costJson = jsonObject.get("cost").getAsJsonObject();
            for (val item : costJson.entrySet())
                cost.put(itemManager.getItem(item.getKey()), item.getValue().getAsInt());

        }
    }
}
