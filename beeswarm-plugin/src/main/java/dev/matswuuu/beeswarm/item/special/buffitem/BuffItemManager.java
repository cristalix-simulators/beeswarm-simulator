package dev.matswuuu.beeswarm.item.special.buffitem;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.item.craftable.usable.boostitem.BoostItemManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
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
