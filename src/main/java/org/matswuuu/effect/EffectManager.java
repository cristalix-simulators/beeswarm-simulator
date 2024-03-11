package org.matswuuu.effect;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class EffectManager {
    UserManager userManager;

    public void addEffect(User user) {
        val effects = user.getEffects();

        effects.computeIfPresent(name, (k, v) -> v.update(user));
        effects.computeIfAbsent(name, k ->
                new Effect(name, getBuffs(), getDuration(), getMax()).update(user));

        new ModTransfer()
                .writeString(name)
                .writeInt(effects.get(name).getAmount())
                .writeDouble(getDuration())
                .send("bss:add_effect", user.getPlayer());
    }






    public Effect update(Effect effect, User user) {
        effect.setTime(System.currentTimeMillis());

        if (amount < max) {
            amount++;

            val stats = user.getStats();
            val entries = buffs. entrySet();
            for (val e : entries) {
                val k = e.getKey();
                val v = e.getValue();
                stats.replace(k, stats.get(k) + v);
            }
        }

        return effect;
    }

    public void remove(User user) {
        val stats = user.getStats();
        val entries = buffs. entrySet();
        for (val e : entries) {
            val k = e.getKey();
            val v = e.getValue();
            stats.replace(k, stats.get(k) - v);
        }

        val effects = user.getEffects();
        effects.remove(name);

        new ModTransfer()
                .writeString(name)
                .send("bss:remove_effect", user.getPlayer());
    }

    @RepeatingTask(period = 20)
    public static class Timer extends BukkitRunnable {
        @Override
        public void run() {
//            User.getUsers().values().forEach(u -> u.getEffects().forEach((a, e) -> {
//                val current = System.currentTimeMillis();
//                if (e.getTime() < current - e.getDuration() * 1_000L) e.remove(u);
//            }));
        }
    }
}
