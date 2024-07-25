package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ArmorManager implements Listener {

    @GenericEventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent<ArmorItem> event) {
            var user = event.getGamePlayer();
        var item = event.getItem();
        unequip(item, user);

        user.setCapacity(user.getCapacity() + item.getCapacity());

        var player = user.getPlayer();
        var equipment = player.getEquipment();
        var itemStack = item.getTexture();
        switch (item.getPart()) {
            case HAT -> equipment.setHelmet(itemStack);
            case BAG -> equipment.setChestplate(itemStack);
            case BELT -> equipment.setLeggings(itemStack);
            case BOOTS -> equipment.setBoots(itemStack);
        }

        new UserEquipPassiveAbilityEvent(user, item).callEvent();
    }

    private void unequip(AbstractShopItem item, User user) {
        var equipment = user.getEquipment();
        var part = item.getPart();
        if (!equipment.containsKey(part)) return;

        var armor = (ArmorItem) equipment.get(part);
        if (armor.equals(item)) return;

        user.setCapacity(user.getCapacity() - armor.getCapacity());
        new UserRemovePassiveAbilityEvent(user, armor).callEvent();
    }

}
