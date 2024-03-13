package org.matswuuu.effect;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;

@RepeatingTask(period = 20)
@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class EffectTimerManager extends BukkitRunnable {
    UserManager userManager;

    @Override
    public void run() {
        val users = userManager.getUsers().values();

        for (val u : users) {
            val effectsCollection = u.getEffects().values();

            for (val e : effectsCollection) {
                val effect = e.getEffect();
                val name = effect.getName();
                val effects = u.getEffects();
                val container = effects.get(name);

                val current = System.currentTimeMillis();
                if (e.getTime() < current - effect.getDuration() * 1_000L) {
                    u.getEffects().remove(name);
                }
            }
        }
    }
}