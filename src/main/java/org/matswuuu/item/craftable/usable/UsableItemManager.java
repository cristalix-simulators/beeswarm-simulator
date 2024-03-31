package org.matswuuu.item.craftable.usable;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.item.ItemManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UsableItemManager {
    @Inject
    public UsableItemManager(ItemManager itemManager) {
        ModTransfer.registerChannel("bss:usable_activate", (p, data) -> {
            val itemName = data.readString();
            val item = (UsableItem) itemManager.getItem(itemName);

            User user = p.getBungeePlayer();
            if (!user.getItems().containsKey(item)) return;

            new PlayerActivateUsableItemEvent(p, item).callEvent();
        });
    }
}
