package org.matswuuu.hive.bee.token;

import lombok.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.RepeatingTask;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;

@Getter
@RequiredArgsConstructor
public class Effect {
    protected final String name;
    protected final HashMap<Stats, Double> buffs;
    protected final double duration;
    protected final int max;

    private int amount = 0;
    private long time = System.currentTimeMillis();

    public Effect update(User user) {
        time = System.currentTimeMillis();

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

        return this;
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
                .send("beeswarm:rem_effect", user.getPlayer());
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
