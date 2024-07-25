package dev.matswuuu.beeswarm.item.shopitem;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.item.shopitem.armor.ArmorItem;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserEquipShopItemListener implements Listener {

    UserRepository userRepository;

    @GenericEventHandler(inheritedEvents = true)
    public void onUserEquipShopItem(UserEquipShopItemEvent<?> event) {
        var user = event.getGamePlayer();
        var item = event.getItem();
        var part = item.getPart();

        user.getEquipment().put(part, item);

        var equippedItem = user.getEquipment().get(part);
        if (!equippedItem.equals(item))
            userRepository.changeStats(user, item.getBuffs(), -1);
    }

}
