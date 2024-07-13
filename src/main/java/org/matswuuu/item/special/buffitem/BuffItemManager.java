package org.matswuuu.item.special.buffitem;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.item.usable.UserActivateUsableItemEvent;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BuffItemManager implements Listener {

    UserRepository userRepository;
    BoostItemManager boostItemManager;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof BuffItem buffItem)) return;

        var user = event.getGamePlayer();

        boostItemManager.execute(user, buffItem);
        userRepository.changeItemAmount(user, buffItem, -1);
    }

}
