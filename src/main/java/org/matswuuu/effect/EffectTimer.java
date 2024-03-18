package org.matswuuu.effect;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class EffectTimer extends BukkitRunnable {
    UserManager userManager;
    BiConsumer<EffectContainer, User> consumer;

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
                    consumer.accept(container, user);
            }
        }
    }
}