package org.matswuuu.hive.bee.abilities.goo;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.token.UserCollectsTokenEvent;
import org.matswuuu.item.special.goo.GooManager;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GlobManager implements Listener {

    GooManager gooManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectsTokenEvent event) {
        if (!(event.getToken() instanceof Glob)) return;

        val user = event.getUser();
        gooManager.setGooArea(user, 4);
    }

}