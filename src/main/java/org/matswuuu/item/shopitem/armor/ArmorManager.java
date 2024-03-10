package org.matswuuu.item.shopitem.armor;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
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
public class ArmorManager implements ShopItemManager {
    ShopManager shopManager;
    ItemManager itemManager;

    @Inject
    public ArmorManager(ShopManager shopManager, ItemManager itemManager) {
        this.shopManager = shopManager;
        this.itemManager = itemManager;

        val files = new String[]{"hat", "bag", "belt", "boots"};
        for (val f : files)
            loadConfig("shopitem/armor/" + f + ".json");
    }

    private void loadConfig(String path) {
        List<AbstractItem> gsonList = GsonUtility.getGsonList(path, new TypeToken<List<ArmorItem>>(){});
        for (val g : gsonList)
            itemManager.addItem(g);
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

            var buffs = GsonUtility.getGson(jsonObject.get("buffs"), EnumMap.class);
            if (buffs == null) buffs = new EnumMap<Stats, Double>(Stats.class);
            Map<String, Integer> shopCost = GsonUtility.getGson(jsonObject.get("shopCost"),
                    new TypeToken<Map<String, Integer>>(){}.getType());
            if (shopCost == null) shopCost = new HashMap<>();

            return new ArmorItem(name, localizedName, description, wordDescription,
                    shop, price, loc, capacity, part, shopCost, buffs);
        }
    }
}
