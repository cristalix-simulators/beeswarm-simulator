package org.matswuuu.effect;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.event.item.UserEffectEndEvent;
import org.matswuuu.user.User;

import java.util.Set;

@RepeatingTask(period = 20)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class EffectTimer extends BukkitRunnable {

    @Override
    public void run() {
        val current = System.currentTimeMillis();

        for (val player : Bukkit.getOnlinePlayers()) {
            User user = player.getBungeePlayer();

            for (val container : Set.copyOf(user.getEffects().values())) {
                val effect = container.getEffect();

                if (container.getTime() < current - effect.getDuration() * 1_000L)
                    new UserEffectEndEvent(user, container).callEvent();
            }
        }
    }

}