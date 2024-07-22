package dev.matswuuu.beeswarm.item.special.microconverter;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.structures.instantconverter.InstantConverterManager;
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
