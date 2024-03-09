package org.matswuuu.item.shopitem.armor;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.Location;
import org.matswuuu.GsonManager;
import org.matswuuu.annotations.Manager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.item.craftable.CraftableItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.ShopItemManager;
import org.matswuuu.item.shopitem.shop.ShopManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArmorManager implements ShopItemManager {
    ShopManager shopManager;
    ItemManager itemManager;
    GsonManager gsonManager;

    @Inject
    public ArmorManager(ShopManager shopManager, ItemManager itemManager,
                        GsonManager gsonManager) {
        this.shopManager = shopManager;
        this.itemManager = itemManager;
        this.gsonManager = gsonManager;

        val files = new String[]{"hat", "bag", "belt", "boots"};
        for (val f : files)
            loadConfig("shopitem/armor/" + f + ".json");
    }

    private void loadConfig(String path) {
        try (val is = new FileInputStream(new File(CONFIG_PATH, path))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);

            val gson = new GsonBuilder()
                    .registerTypeAdapter(ArmorItem.class, new Deserializer())
                    .create();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val item = gson.fromJson(l, ArmorItem.class);
                itemManager.addItem(item);
            }
        } catch (IOException ignore) {}
    }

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

    @SuppressWarnings("unchecked")
    public class Deserializer implements JsonDeserializer<ArmorItem> {
        @Override
        public ArmorItem deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();
            val part = User.Equipment.valueOf(
                    jsonObject.get("part").getAsString());
            val shop = jsonObject.get("shop").getAsString();
            val price = jsonObject.get("price").getAsInt();
            val capacity = jsonObject.get("capacity").getAsInt();
            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            val gson = gsonManager.getGson();
            var buffs = gson.fromJson(jsonObject.get("buffs"), EnumMap.class);
            if (buffs == null) buffs = new EnumMap<Stats, Double>(Stats.class);
            var shopCost = gson.fromJson(jsonObject.get("shopCost"), HashMap.class);
            if (shopCost == null) shopCost = new HashMap<>();

            return new ArmorItem(name, localizedName, description, wordDescription,
                    shop, price, loc, capacity, part, shopCost, buffs);
        }
    }
}
