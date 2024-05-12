package org.matswuuu.item.shopitem.armor;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.Equipment;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = ArmorItem.class, files = {"hat", "bag", "belt", "boots"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ArmorManager implements Manager, JsonDeserializer<ArmorItem> {

    @EventHandler
    public void onUserEquipsShopItem(UserEquipShopItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof ArmorItem armor)) return;

        val user = event.getUser();
        unequip(item, user);

        val equipment = user.getEquipment();
        val part = item.getPart();
        equipment.put(part, item);

        user.setCapacity(user.getCapacity() + armor.getCapacity());

        for (val e : armor.getStats().entrySet())
            user.changeStats(e.getKey(), e.getValue());
    }

    private void unequip(ShopItem item, User user) {
        val equipment = user.getEquipment();
        val part = item.getPart();

        if (!equipment.containsKey(part)) return;

        val armor = (ArmorItem) equipment.get(part);
        user.setCapacity(user.getCapacity() - armor.getCapacity());

        val entries = armor.getStats().entrySet();
        for (val e : entries)
            user.changeStats(e.getKey(), -e.getValue());
    }

    @Override
    public ArmorItem deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val shop = jsonObject.get("shop").getAsString();
        val price = jsonObject.get("price").getAsInt();
        val part = Equipment.valueOf(
                jsonObject.get("part").getAsString());
        val capacity = jsonObject.get("capacity").getAsInt();
        val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));
        val shopCost = GsonUtility.getItemMap(jsonObject.get("shopCost"));

        return new ArmorItem(name, localizedName, description, shop,
                price, capacity, part, shopCost, buffs);
    }

}
