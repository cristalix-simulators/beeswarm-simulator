package org.matswuuu.item.special.microconverter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.AbstractManager;
import org.matswuuu.event.item.UserActivatesUsableItemEvent;
import org.matswuuu.structures.converter.InstantConverterManager;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class MicroConverterManager implements AbstractManager {

    InstantConverterManager instantConverterManager;

    @EventHandler
    public void onPlayerActivateUsableItem(UserActivatesUsableItemEvent event) {
        if (!(event.getItem() instanceof MicroConverter microConverter)) return;

        val user = event.getUser();

        if (instantConverterManager.convert(user))
            user.changeItemAmount(microConverter, -1);
    }

}
