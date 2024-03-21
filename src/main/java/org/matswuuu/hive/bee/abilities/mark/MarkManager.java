package org.matswuuu.hive.bee.abilities.mark;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.bee.PlayerCollectTokenEvent;
import org.matswuuu.field.FieldManager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MarkManager implements Listener {
    FieldManager fieldManager;

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        val ability = event.getAbility();
        if (ability.getClass() != Mark.class) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val loc = event.getFlowerBlock().getBlock();
        val mid = fieldManager.getMid(loc);

        val effects = user.getEffects();
        effects.computeIfPresent(texture, (k, v) -> v.update(user));
        effects.computeIfAbsent(texture, k ->
                new Effect(texture, new HashMap<Stats, Double>() {{
                    put(Stats.POLLEN, 0.0);
                }}, duration, 3).update(user)
        );

        val effect = effects.get(texture);

        new ModTransfer()
                .writeInt(mid.getBlockX())
                .writeInt(mid.getBlockY() + 1)
                .writeInt(mid.getBlockZ())
                .writeInt(effect.getAmount())
                .send("beeswarm:create_mark", user.getPlayer());

    }
}
