package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Service;

@Service
public class ArmorManager {

    @GenericEventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent<ArmorItem> event) {
        var user = event.getGamePlayer();
        var item = event.getCurrentItem();
        unequip(event.getPreviousItem(), user);

        user.getStats().merge(Stats.CAPACITY, item.getBuffs().get(Stats.CAPACITY), Double::sum);

        var player = user.getPlayer();
        var equipment = player.getEquipment();
        var itemStack = item.getTexture();
        switch (item.getPart()) {
            case HAT -> equipment.setHelmet(itemStack);
            case BAG -> equipment.setChestplate(itemStack);
            case BELT -> equipment.setLeggings(itemStack);
            case BOOTS -> equipment.setBoots(itemStack);
        }

        new UserEquipPassiveAbilityEvent<>(user, item).callEvent();
    }

    private void unequip(AbstractShopItem item, User user) {
        if (item == null) return;

        var equipment = user.getEquipment();
        var part = item.getPart();
        if (!equipment.containsKey(part)) return;

        var armor = (ArmorItem) equipment.get(part);
        user.getStats().merge(Stats.CAPACITY, -item.getBuffs().get(Stats.CAPACITY), Double::sum);
        new UserRemovePassiveAbilityEvent(user, armor).callEvent();
    }

}
