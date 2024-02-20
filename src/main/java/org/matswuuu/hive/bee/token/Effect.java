package org.matswuuu.hive.bee.token;

import lombok.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.annotations.Thread;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

@Getter
@RequiredArgsConstructor
public class Effect {
    private final Stats stat;
    private final double percent;
    private final double duration;
    private final int max;

    private int amount = 0;
    private long time = System.currentTimeMillis();

    public Effect update(User user) {
        time = System.currentTimeMillis();

        if (amount < max) {
            amount++;

            val stats = user.getStats();
            stats.replace(stat, stats.get(stat) + percent);
        }

        return this;
    }

    public void remove(User user, Class<? extends Ability> ability) {
        val stats = user.getStats();
        stats.replace(stat, stats.get(stat) - percent * amount);
        user.getEffects().remove(ability);
    }

    @Thread(period = 20)
    public static class Timer extends BukkitRunnable {
        @Override
        public void run() {
            User.getUsers().values().forEach(u -> u.getEffects().forEach((a, e) -> {
                val current = System.currentTimeMillis();
                if (e.getTime() < current - e.getDuration() * 1_000L) e.remove(u, a);
            }));
        }
    }
}
