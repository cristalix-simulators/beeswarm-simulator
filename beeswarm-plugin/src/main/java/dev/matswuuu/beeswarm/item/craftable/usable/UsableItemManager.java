package dev.matswuuu.beeswarm.item.craftable.usable;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UsableItemManager {

    ItemService itemService;

    @MessageHandler("bss:usable_activate")
    public void onPlayerActivateUsableItem(@Sender User user, String itemName) {
        var item = itemService.getItem(itemName);
        if (!user.getItems().containsKey(item)) return;
        new UserActivateUsableItemEvent<>(user, item, -1).callEvent();
    }

}
