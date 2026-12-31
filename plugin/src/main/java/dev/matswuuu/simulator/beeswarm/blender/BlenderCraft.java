package dev.matswuuu.simulator.beeswarm.blender;

import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;

/**
 * A player's running blender craft. Items are crafted one after another, each taking
 * {@link #craftDurationMillis}.
 *
 * <p>The craft only progresses while its player is online: its clock is {@link #resume resumed} when
 * they join and {@link #pause paused} when they quit, and only the crafting time banked so far is
 * saved. A craft read from the database starts paused.
 *
 * <p>The duration is copied from the recipe when the craft starts, so a config change does not
 * shift a craft already running.
 */
@Data
public class BlenderCraft {

    private static final long PAUSED = -1;

    private final String itemName;
    /**
     * How many items are being crafted, the finished ones not yet claimed included.
     */
    private BigNumber quantity;
    private final long craftDurationMillis;
    /**
     * Crafting time banked up to {@link #resumedAt}, counted from the start of the first unclaimed
     * item. Saved.
     */
    private long progressMillis;
    /**
     * Epoch millis the clock last resumed at, {@value #PAUSED} while paused. Runtime only.
     */
    private long resumedAt = PAUSED;

    /**
     * Creates a paused craft.
     */
    public BlenderCraft(String itemName,
                        BigNumber quantity,
                        long craftDurationMillis,
                        long progressMillis) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.craftDurationMillis = craftDurationMillis;
        this.progressMillis = progressMillis;
    }

    public boolean isRunning() {
        return resumedAt != PAUSED;
    }

    /**
     * Starts the clock, as when the player joins. Does nothing if it already runs.
     */
    public void resume(long now) {
        if (!isRunning()) {
            this.resumedAt = now;
        }
    }

    /**
     * Banks the time crafted so far and stops the clock, as when the player quits.
     */
    public void pause(long now) {
        this.progressMillis = getElapsedMillis(now);
        this.resumedAt = PAUSED;
    }

    /**
     * @return the crafting time from the start of the first unclaimed item, online time only
     */
    public long getElapsedMillis(long now) {
        long running = isRunning() ? Math.max(0, now - resumedAt) : 0;
        long elapsed = progressMillis + running;
        // Saturates rather than wrapping, after a finish of a huge craft
        return elapsed < 0 ? Long.MAX_VALUE : elapsed;
    }

    /**
     * Banks the crafting time of every item, finishing them all at once, as a speedup does. The
     * clock keeps its state; any time it adds past the total changes nothing.
     */
    public void finish(long now) {
        double totalMillis = quantity.toDouble() * craftDurationMillis;
        this.progressMillis = totalMillis >= Long.MAX_VALUE ? Long.MAX_VALUE : (long) Math.ceil(totalMillis);
        if (isRunning()) {
            this.resumedAt = now;
        }
    }

    /**
     * @return how many items are finished and not yet claimed
     */
    public BigNumber getCrafted(long now) {
        return new BigNumber((double) getElapsedMillis(now) / craftDurationMillis).atMost(quantity);
    }

    /**
     * @return how many items are not yet finished
     */
    public BigNumber getRemaining(long now) {
        return quantity.subtract(getCrafted(now));
    }

    public boolean isComplete(long now) {
        return getCrafted(now).greaterThanOrEqual(quantity);
    }

    /**
     * Drops the unfinished items, keeping the finished ones. The partial progress of the next item
     * is lost, so what is left is complete.
     *
     * @return how many items were dropped
     */
    public BigNumber cancelRemaining(long now) {
        BigNumber crafted = getCrafted(now).floor();
        BigNumber cancelled = quantity.subtract(crafted);
        this.quantity = crafted;
        double craftedMillis = crafted.toDouble() * craftDurationMillis;
        this.progressMillis = craftedMillis >= Long.MAX_VALUE ? Long.MAX_VALUE : (long) craftedMillis;
        if (isRunning()) {
            this.resumedAt = now;
        }
        return cancelled;
    }

    /**
     * Takes {@code claimed} finished items out of the craft. The next item keeps the progress it
     * made, since exactly the time the claimed items took is taken off the banked time.
     *
     * @param claimed at most {@link #getCrafted}
     */
    public void claim(BigNumber claimed, long now) {
        this.quantity = quantity.subtract(claimed);
        this.progressMillis = getElapsedMillis(now) - claimed.toLong() * craftDurationMillis;
        if (isRunning()) {
            this.resumedAt = now;
        }
    }

}
