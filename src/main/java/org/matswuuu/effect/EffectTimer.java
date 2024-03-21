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
        val players = Bukkit.getOnlinePlayers();
        for (val player : players) {
            User user = player.getBungeePlayer();
            val effectsCollection = new HashSet<>(user.getEffects().values());

            for (val e : effectsCollection) {
                val effect = e.getEffect();
                val name = effect.getEffectName();
                val effects = user.getEffects();
                val container = effects.get(name);

                val current = System.currentTimeMillis();
                if (e.getTime() < current - effect.getDuration() * 1_000L)
                    new PlayerEffectEndsEvent(player, container).callEvent();
            }
        }
    }
}