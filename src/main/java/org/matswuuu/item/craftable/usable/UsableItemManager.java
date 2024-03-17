package org.matswuuu.item.craftable.usable;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.item.ItemManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UsableItemManager {
    ItemManager itemManager;

    @Inject
    public UsableItemManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        ModTransfer.registerChannel("bss:usable_activate", (p, data) -> {
            val itemName = data.readString();
            val item = (UsableItem) itemManager.getItem(itemName);

            new PlayerActivateUsableItemEvent(p, item).callEvent();
        });
    }
}
