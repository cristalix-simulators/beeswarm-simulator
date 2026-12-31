package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.List;
import java.util.function.Predicate;

/**
 * An active timed buff of a player.
 *
 * @param displayName the name the buff HUD shows
 * @param display     the icon the buff HUD shows
 * @param duration    how long the buff lasts from when it was last applied, or {@link Duration#ZERO}
 *                    if it never expires on its own
 * @param expireTime  the epoch millis the buff ends at
 * @param stats       the stats of all stacks together
 * @param condition   when the stats count, tested every time the player's stats are calculated, or
 *                    {@code null} if they always count. The stats are only recalculated when
 *                    something the condition reads tells the player to, such as
 *                    {@link BeeSwarmPlayer#setStandingField}
 */
public record Buff(String displayName,
                   Display display,
                   int stacks,
                   Duration duration,
                   long expireTime,
                   List<Stat> stats,
                   @Nullable Predicate<BeeSwarmPlayer> condition) {

    /**
     * Creates a buff whose stats always count.
     */
    public Buff(String displayName,
                Display display,
                int stacks,
                Duration duration,
                long expireTime,
                List<Stat> stats) {
        this(displayName, display, stacks, duration, expireTime, stats, null);
    }

    /**
     * Creates a buff that never expires on its own and has to be removed.
     */
    public static Buff permanent(String displayName, Display display, int stacks, List<Stat> stats) {
        return new Buff(displayName, display, stacks, Duration.ZERO, Long.MAX_VALUE, stats);
    }

    public boolean isExpired(long now) {
        return expireTime <= now;
    }

    public boolean isPermanent() {
        return expireTime == Long.MAX_VALUE;
    }

    public boolean isConditional() {
        return condition != null;
    }

    /**
     * @return whether the stats count for the player now
     */
    public boolean isActive(BeeSwarmPlayer simulatorPlayer) {
        return condition == null || condition.test(simulatorPlayer);
    }

}
