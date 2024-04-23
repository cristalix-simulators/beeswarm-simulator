package org.matswuuu.hive.bee.abilities.boost;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.effect.Effect;
import org.matswuuu.events.token.PlayerCollectTokenEvent;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoostManager implements Listener {

    BoostItemManager boostItemManager;

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        val token = event.getToken();
        if (token.getClass() != BoostAbility.class) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        boostItemManager.execute(user, (Effect) token);
    }

}
