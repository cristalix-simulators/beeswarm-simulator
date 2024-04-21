package org.matswuuu.item.special.nightbell;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class NightBellManager implements Listener {

    @EventHandler
    public void onPlayerActivateUsableItem(PlayerActivateUsableItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof NightBell nightBell)) return;

        Bukkit.getWorld("start").setTime(12_250);

        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        user.changeItemAmount(nightBell, -1);
    }
}
