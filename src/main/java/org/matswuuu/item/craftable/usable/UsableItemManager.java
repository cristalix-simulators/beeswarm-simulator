package org.matswuuu.item.craftable.usable;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.AbstractManager;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.event.item.UserActivatesUsableItemEvent;
import org.matswuuu.item.ItemManager;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UsableItemManager implements AbstractManager {

    @Inject
    public UsableItemManager(ItemManager itemManager) {
        UserModTransfer.registerUserChannel("bss:usable_activate", (u, data) -> {
            val itemName = data.readString();
            val item = (UsableItem) itemManager.getItem(itemName);

            if (!u.getItems().containsKey(item)) return;

            new UserActivatesUsableItemEvent(u, item).callEvent();
        });
    }

}
