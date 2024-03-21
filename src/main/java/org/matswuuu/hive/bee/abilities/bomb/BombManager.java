package org.matswuuu.hive.bee.abilities.bomb;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.bee.PlayerCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BombManager implements Listener {
    FieldManager fieldManager;

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        val ability = event.getAbility();
        if (ability.getClass() != Bomb.class) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val bee = event.getBee();
        val fb = event.getFlowerBlock();

        fb.decrease();

        val base = user.getStats().get(Stats.BOMB_POLLEN);
        val collected = base + base * bee.getLevel() * 0.1;

        fieldManager.addPollen(player, fb, collected);
    }
}
