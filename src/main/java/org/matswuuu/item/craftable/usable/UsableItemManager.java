package org.matswuuu.item.craftable.usable;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.item.ItemService;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class UsableItemManager implements InitializableManager {

    ItemService itemService;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerUserChannel("bss:usable_activate", (u, data) -> {
            val itemName = data.readString();
            val item = (UsableItem) itemService.getItem(itemName);

            if (!u.getItems().containsKey(item)) return;

            new UserActivateUsableItemEvent(u, item).callEvent();
        });
    }

}
