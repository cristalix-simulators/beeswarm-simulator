package org.matswuuu.effect;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.event.item.UserEffectEndsEvent;
import org.matswuuu.user.User;

@RepeatingTask(period = 20)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class EffectTimer extends BukkitRunnable {

    @Override
    public void run() {
        val current = System.currentTimeMillis();

        for (val player : Bukkit.getOnlinePlayers()) {
            User user = player.getBungeePlayer();

            val array = user.getEffects().values().stream().toList();
            val size = array.size();
            for (int i = 0; i < size; i++) {
                val container = array.get(i);
                val effect = container.getEffect();

                if (container.getTime() < current - effect.getDuration() * 1_000L)
                    new UserEffectEndsEvent(user, container).callEvent();
            }
        }
    }

}