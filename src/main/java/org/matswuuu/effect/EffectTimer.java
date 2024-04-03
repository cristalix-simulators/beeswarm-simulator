package org.matswuuu.effect;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.events.item.PlayerEffectEndsEvent;
import org.matswuuu.user.User;

import java.util.HashSet;

@RepeatingTask(period = 20)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class EffectTimer extends BukkitRunnable {

    @Override
    public void run() {
        for (val player : Bukkit.getOnlinePlayers()) {
            User user = player.getBungeePlayer();

            val array = user.getEffects().values().stream().toList();
            val size = array.size();
            for (int i = 0; i < size; i++) {
                val container = array.get(i);
                val effect = container.getEffect();

                val current = System.currentTimeMillis();
                if (container.getTime() < current - effect.getDuration() * 1_000L)
                    new PlayerEffectEndsEvent(player, container).callEvent();
            }
        }
    }
}