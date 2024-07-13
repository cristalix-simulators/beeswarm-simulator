package org.matswuuu.item.special.nightbell;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.item.usable.UserActivateUsableItemEvent;
import org.matswuuu.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class NightBellManager implements Listener {

    UserRepository userRepository;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof NightBell nightBell)) return;

        for (var w : Bukkit.getWorlds())
            w.setTime(12_250);

        var user = event.getGamePlayer();
        userRepository.changeItemAmount(user, nightBell, -1);
    }

}