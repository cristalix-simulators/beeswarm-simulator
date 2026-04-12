package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.inventory.InventoryMenu;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UsableItemService {

    InventoryMenu inventoryMenu;

    public void useItem(User gamePlayer, AbstractItem item, int amount) {
        for (var i = 0; i < Math.min(amount, 10); i++) {
            var event = new UserActivateUsableItemEvent<>(gamePlayer, item, -1);
            event.callEvent();
            if (event.getAmount() != 0) { // If event is not cancelled
                var itemName = item.getName();
                new UserCompleteTaskEvent(gamePlayer, QuestRequirement.USE_ITEM, itemName, 1).callEvent();
                inventoryMenu.updateItem(gamePlayer, itemName);
                log.info("{} used {}:{}", gamePlayer.getId(), itemName, 1);
            }
        }
    }

}
