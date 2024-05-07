package org.matswuuu.item.craftable.usable;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.event.item.UserActivatesUsableItemEvent;
import org.matswuuu.item.ItemManager;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class UsableItemManager implements InitializableManager {

    ItemManager itemManager;

    @Override
    public void initialize() {
        UserModTransfer.registerUserChannel("bss:usable_activate", (u, data) -> {
            val itemName = data.readString();
            val item = (UsableItem) itemManager.getItem(itemName);

            if (!u.getItems().containsKey(item)) return;

            new UserActivatesUsableItemEvent(u, item).callEvent();
        });
    }

}
