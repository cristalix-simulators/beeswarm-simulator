package org.matswuuu.item.craftable.usable.special.microconverter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.structures.converter.InstantConverterManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MicroConverterManager implements Listener {
    InstantConverterManager instantConverterManager;

    @EventHandler
    public void onPlayerActivateUsableItem(PlayerActivateUsableItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof MicroConverter microConverter)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        if (instantConverterManager.convert(player))
            user.changeItemAmount(microConverter, -1);
    }
}
