package org.matswuuu.item.special.buffitem;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.AbstractManager;
import org.matswuuu.event.item.UserActivatesUsableItemEvent;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class BuffItemManager implements AbstractManager {

    BoostItemManager boostItemManager;

    @EventHandler
    public void onUserActivatesUsableItem(UserActivatesUsableItemEvent event) {
        if (!(event.getItem() instanceof BuffItem buffItem)) return;

        val user = event.getUser();

        boostItemManager.execute(user, buffItem);
        user.changeItemAmount(buffItem, -1);
    }

}
