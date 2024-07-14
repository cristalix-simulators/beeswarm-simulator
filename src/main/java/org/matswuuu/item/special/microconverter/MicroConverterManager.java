package org.matswuuu.item.special.microconverter;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.item.usable.UserActivateUsableItemEvent;
import org.matswuuu.structures.instantconverter.InstantConverterManager;
import org.matswuuu.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MicroConverterManager implements Listener {

    UserRepository userRepository;
    InstantConverterManager instantConverterManager;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof MicroConverter microConverter)) return;

        var user = event.getGamePlayer();
        if (instantConverterManager.convert(user))
            userRepository.changeItemAmount(user, microConverter, -1);
    }

}
