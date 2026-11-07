package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.Stat;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Collection;
import java.util.List;

/**
 * Applies and expires the timed stat buffs kept on {@link BeeSwarmPlayer}.
 *
 * <p>A buff is known by name. Applying a buff the player already has adds a stack, up to its max
 * stacks, and restarts its duration; its stats are the stats of one stack times the stacks. When a
 * buff ends, its stats are recalculated. Buffs are runtime only and are dropped when the player
 * leaves.
 */
public class BuffService {

    public static final long TICKS_INTERVAL = 20;

    /**
     * Gives the player the buff, or adds a stack to the one they have and
     * restarts its duration.
     *
     * @param stackStats the stats one stack gives, which must be registered on
     *                   the player
     * @param maxStacks  the most stacks the buff reaches, at least {@code 1}
     */
    public void apply(BeeSwarmPlayer simulatorPlayer,
                      String name,
                      Collection<Stat> stackStats,
                      Duration duration,
                      int maxStacks) {
        // The stats of a buff applied anew may differ after a config reload.
        int stacks = simulatorPlayer.getBuff(name)
                .map(buff -> Math.clamp(maxStacks, 1, buff.stacks() + 1))
                .orElse(1);

        List<Stat> stats = stackStats.stream()
                .map(stat -> {
                    Stat copy = stat.copy();
                    copy.setValue(stat.getValue() * stacks);
                    return copy;
                })
                .toList();

        long expireTime = System.currentTimeMillis() + duration.toMillis();
        simulatorPlayer.putBuff(name, new Buff(stacks, expireTime, stats));
    }

    /**
     * Ends the buffs whose duration ran out and recalculates their stats.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        for (Player player : Bukkit.getOnlinePlayers()) {
            BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
            if (simulatorPlayer == null) continue;
            simulatorPlayer.removeExpiredBuffs(now);
        }
    }

}
