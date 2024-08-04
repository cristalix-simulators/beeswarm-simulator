package dev.matswuuu.beeswarm.item.craftable.usable;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import org.springframework.stereotype.Component;

@Component
public class UserActivateUsableItemListener {

    @MessageHandler("bss:usable_activate")
    public void onPlayerActivateUsableItem(@Sender User user, String itemName) {
        var userItems = user.getItems();
        if (!userItems.containsKey(itemName)) return;
        new UserActivateUsableItemEvent<>(user, userItems.get(itemName), -1).callEvent();
    }

}
