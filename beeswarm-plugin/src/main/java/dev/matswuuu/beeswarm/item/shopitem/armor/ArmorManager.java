package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserRemovePassiveAbilityEvent;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ArmorManager implements Listener {

    UserRepository userRepository;

    @EventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent event) {
        if (!(event.getItem() instanceof ArmorItem armor)) return;

        var user = event.getGamePlayer();
        unequip(armor, user);

        user.getEquipment().put(armor.getPart(), armor);
        user.setCapacity(user.getCapacity() + armor.getCapacity());
        userRepository.changeStats(user, armor.getBuffs(), 1);

        var player = user.getPlayer();
        var equipment = player.getEquipment();
        var itemStack = armor.getTexture();
        switch (armor.getPart()) {
            case HAT -> equipment.setHelmet(itemStack);
            case BAG -> equipment.setChestplate(itemStack);
            case BELT -> equipment.setLeggings(itemStack);
            case BOOTS -> equipment.setBoots(itemStack);
        }

        new UserEquipPassiveAbilityEvent(user, armor).callEvent();
    }

    private void unequip(AbstractShopItem item, User user) {
        var equipment = user.getEquipment();
        var part = item.getPart();
        if (!equipment.containsKey(part)) return;

        var armor = (ArmorItem) equipment.get(part);
        if (armor.equals(item)) return;

        user.setCapacity(user.getCapacity() - armor.getCapacity());
        userRepository.changeStats(user, armor.getBuffs(), -1);

        new UserRemovePassiveAbilityEvent(user, armor).callEvent();
    }

}
