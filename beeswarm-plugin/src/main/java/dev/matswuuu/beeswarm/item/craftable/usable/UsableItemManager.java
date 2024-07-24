package dev.matswuuu.beeswarm.item.craftable.usable;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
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

    UserDataService userDataService;
    ItemService itemService;

//    @MessageHandler("bss:usable_activate")
//    public void onPlayerActivateUsableItem(Player player, AdvancedModTransfer data) {
//        var itemName = data.readString();
//        var item = (UsableItem) itemService.getItem(itemName);
//
//        var user = userDataService.getUser(player.getUniqueId());
//        if (!user.getItems().containsKey(item)) return;
//
//        new UserActivateUsableItemEvent(user, item).callEvent();
//    }

}
