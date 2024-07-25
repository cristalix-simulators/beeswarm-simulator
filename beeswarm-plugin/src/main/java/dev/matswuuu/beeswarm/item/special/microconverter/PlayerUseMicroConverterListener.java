package dev.matswuuu.beeswarm.item.special.microconverter;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.structures.instantconverter.InstantConverterManager;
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
public class PlayerUseMicroConverterListener implements Listener {

    InstantConverterManager instantConverterManager;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<MicroConverter> event) {
        if (!instantConverterManager.convert(event.getGamePlayer())) event.setAmount(0);
    }
}
