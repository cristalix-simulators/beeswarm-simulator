package org.matswuuu.hive.bee.abilities.boost;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.token.PlayerCollectTokenEvent;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.bee.PlayerCollectTokenEvent;
import org.matswuuu.hive.bee.abilities.AbstractBoostAbility;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.user.User;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoostManager implements Listener {
    BoostItemManager boostItemManager;

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
//        val ability = event.getAbility();
//        if (!(ability instanceof AbstractBoostAbility boostAbility)) return;
//
//        val player = event.getPlayer();
//        User user = player.getBungeePlayer();
//        boostItemManager.execute(user, boostAbility);
    }
}
