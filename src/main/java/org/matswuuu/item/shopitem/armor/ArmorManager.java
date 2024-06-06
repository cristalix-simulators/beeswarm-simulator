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
import org.matswuuu.event.user.UserEquipPassiveAbilityEvent;
import org.matswuuu.event.user.UserRemovePassiveAbilityEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.PassiveAbility;
import org.matswuuu.user.Equipment;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;
import java.util.ArrayList;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ArmorManager implements Manager, JsonDeserializer<ArmorItem> {

    UserRepository userRepository;;

    @EventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent event) {
        if (!(event.getItem() instanceof ArmorItem armor)) return;

        val user = event.getUser();
        unequip(armor, user);

        user.getEquipment().put(armor.getPart(), armor);
        user.setCapacity(user.getCapacity() + armor.getCapacity());
        userRepository.changeStats(user, armor.getBuffs(), 1);

        val player = user.getPlayer();
        val equipment = player.getEquipment();
        val itemStack = armor.getTexture();
        switch (armor.getPart()) {
            case HAT -> equipment.setHelmet(itemStack);
            case BAG -> equipment.setChestplate(itemStack);
            case BELT -> equipment.setLeggings(itemStack);
            case BOOTS -> equipment.setBoots(itemStack);
        }

        new UserEquipPassiveAbilityEvent(user, armor).callEvent();
    }

    private void unequip(AbstractShopItem item, User user) {
        val equipment = user.getEquipment();
        val part = item.getPart();
        if (!equipment.containsKey(part)) return;

        val armor = (ArmorItem) equipment.get(part);
        user.setCapacity(user.getCapacity() - armor.getCapacity());

        userRepository.changeStats(user, armor.getBuffs(), -1);

        new UserRemovePassiveAbilityEvent(user, armor).callEvent();
    }

    @EventHandler
    public void onUserEquipPassiveAbility(UserEquipPassiveAbilityEvent event) {
        val user = event.getUser();
        val ability = event.getPassiveAbility();
        val description = ability.getBuffs().entrySet().stream()
                .map(e -> I18n.of(e.getKey().getName(), e.getValue()))
                .toList();

        new AdvancedModTransfer()
                .writeString(ability.getName())
                .writeString(ability.getLocalizedName())
                .writeStringCollection(description)
                .writeItem(ability.getTexture())
                .send("bss:add_passive", user);
    }

    @EventHandler
    public void onUserRemovePassiveAbility(UserRemovePassiveAbilityEvent event) {
        val user = event.getUser();
        val ability = event.getPassiveAbility();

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
