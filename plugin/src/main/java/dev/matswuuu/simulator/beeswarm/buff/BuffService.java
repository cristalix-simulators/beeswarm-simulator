package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Applies and expires the timed stat buffs kept on {@link BeeSwarmPlayer}.
 *
 * <p>A buff is known by name. Applying a buff the player already has adds a stack, up to its max
 * stacks, and restarts its duration; its stats are the stats of one stack times the stacks. When a
 * buff ends, its stats are recalculated. A buff bound to a field only counts while the player
 * stands on it, see {@link BeeSwarmPlayer#setStandingField}. Buffs are runtime only and are dropped
 * when the player leaves.
 */
public class BuffService {

    public static final long TICKS_INTERVAL = 20;

    /**
     * Gives the player the buff, or adds a stack to the one they have and
     * restarts its duration.
     *
     * @param displayName the name the buff HUD shows
     * @param display     the icon the buff HUD shows
     * @param stackStats  the stats one stack gives, which must be registered on
     *                    the player
     * @param maxStacks   the most stacks the buff reaches, at least {@code 1}
     */
    public void apply(BeeSwarmPlayer simulatorPlayer,
                      String name,
                      String displayName,
                      Display display,
                      Collection<Stat> stackStats,
                      Duration duration,
                      int maxStacks) {
        apply(simulatorPlayer, name, displayName, display, stackStats, duration, maxStacks, null);
    }

    /**
     * Gives the player the buff, or adds a stack to the one they have and restarts its duration.
     * A buff bound to a field only counts while the player stands on it; applying it with another
     * field moves it there and starts over from one stack.
     *
     * @param displayName the name the buff HUD shows
     * @param display     the icon the buff HUD shows
     * @param stackStats  the stats one stack gives, which must be registered on
     *                    the player
     * @param maxStacks   the most stacks the buff reaches, at least {@code 1}
     * @param field       the name of the field the buff only counts on, or {@code null} if it
     *                    counts everywhere
     */
    public void apply(BeeSwarmPlayer simulatorPlayer,
                      String name,
                      String displayName,
                      Display display,
                      Collection<Stat> stackStats,
                      Duration duration,
                      int maxStacks,
                      @Nullable String field) {
        // The stats of a buff applied anew may differ after a config reload.
        int stacks = simulatorPlayer.getBuff(name)
                .filter(buff -> Objects.equals(buff.field(), field))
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
        simulatorPlayer.putBuff(name, new Buff(displayName, display, stacks, duration, expireTime, stats, field));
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

    /**
     * The buffs the player has, for the buff HUD. Built anew on every call, as the HUD keeps it to
     * compare the next one against.
     */
    public BuffHudPayload createHudPayload(BeeSwarmPlayer simulatorPlayer) {
        List<BuffHudPayload.Entry> entries = simulatorPlayer.getBuffs().entrySet().stream()
                .map(BuffService::createHudEntry)
                .toList();
        return new BuffHudPayload(System.currentTimeMillis(), entries);
    }

    private static BuffHudPayload.Entry createHudEntry(Map.Entry<String, Buff> e) {
        Buff buff = e.getValue();
        List<String> stats = buff.stats().stream()
                .map(Stat::getWithName)
                .toList();
        return new BuffHudPayload.Entry(
                e.getKey(),
                buff.displayName(),
                buff.display(),
                buff.stacks(),
                buff.isPermanent() ? 0 : buff.duration().toMillis(),
                buff.isPermanent() ? 0 : buff.expireTime(),
                stats
        );
    }

}
