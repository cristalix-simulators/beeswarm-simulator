package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import org.jetbrains.annotations.Nullable;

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
 * @param field       the name of the field the stats only count on while the player stands on it,
 *                    or {@code null} if they count everywhere
 */
public record Buff(String displayName,
                   Display display,
                   int stacks,
                   Duration duration,
                   long expireTime,
                   List<Stat> stats,
                   @Nullable String field) {

    /**
     * Creates a buff whose stats count everywhere.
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

    /**
     * @param standingField the name of the field the player stands on, or {@code null} if none
     * @return whether the stats count for a player standing there
     */
    public boolean isActive(@Nullable String standingField) {
        return field == null || field.equals(standingField);
    }

    /**
     * @return whether the stats start or stop counting when the player moves from one field to
     * another, given the two differ
     */
    public boolean dependsOn(@Nullable String fromField, @Nullable String toField) {
        return field != null && (field.equals(fromField) || field.equals(toField));
    }

}
