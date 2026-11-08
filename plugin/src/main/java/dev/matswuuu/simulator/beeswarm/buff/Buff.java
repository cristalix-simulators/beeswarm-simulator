package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;

import java.time.Duration;
import java.util.List;

/**
 * An active timed buff of a player.
 *
 * @param displayName the name the buff HUD shows
 * @param display     the icon the buff HUD shows
 * @param duration    how long the buff lasts from when it was last applied, or {@link Duration#ZERO}
 *                    if it never expires on its own
 * @param expireTime  the epoch millis the buff ends at
 * @param stats       the stats of all stacks together
 */
public record Buff(String displayName,
                   Display display,
                   int stacks,
                   Duration duration,
                   long expireTime,
                   List<Stat> stats) {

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

}
