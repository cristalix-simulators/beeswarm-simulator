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
import org.matswuuu.item.PassiveAbility;
import org.matswuuu.user.Equipment;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;
import java.util.ArrayList;

@GsonDeserializer(clazz = ArmorItem.class, files = {"hat", "bag", "belt", "boots"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ArmorManager implements Manager, JsonDeserializer<ArmorItem> {

    @EventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent event) {
        if (!(event.getItem() instanceof ArmorItem armor)) return;

        val user = event.getUser();
        unequip(armor, user);

        user.getEquipment().put(armor.getPart(), armor);
        user.setCapacity(user.getCapacity() + armor.getCapacity());

        for (val e : armor.getBuffs().entrySet())
            user.changeStats(e.getKey(), e.getValue());

        addPassive(user, armor);
    }

    private void unequip(AbstractShopItem item, User user) {
        val equipment = user.getEquipment();
        val part = item.getPart();
        if (!equipment.containsKey(part)) return;

        val armor = (ArmorItem) equipment.get(part);
        user.setCapacity(user.getCapacity() - armor.getCapacity());

        for (val e : armor.getBuffs().entrySet())
            user.changeStats(e.getKey(), -e.getValue());

        removePassive(user, armor);
    }

    public void addPassive(User user, PassiveAbility ability) {
        val description = new ArrayList<String>();
        for (val e : ability.getBuffs().entrySet())
            description.add(I18n.of(e.getKey().getName(), e.getValue()));

        new AdvancedModTransfer()
                .writeString(ability.getName())
                .writeString(ability.getLocalizedName())
                .writeStringCollection(description)
                .writeItem(ability.getTexture())
                .send("bss:add_passive", user);
    }

    public void removePassive(User user, PassiveAbility ability) {
        new AdvancedModTransfer()
                .writeString(ability.getName())
                .send("bss:remove_passive", user);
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
