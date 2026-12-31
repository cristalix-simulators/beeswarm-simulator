package dev.matswuuu.simulator.beeswarm.swarm;

/**
 * The client's estimate of the server tick, kept from the ticks the server stamps on its payloads.
 *
 * <p>The estimate deliberately trails the server by the one-way network delay and is never
 * corrected for it. Whatever the server does at tick {@code t} reaches the client when this clock
 * reads {@code t}, so the bees and the server's effects line up at any ping, and anything the
 * server schedules a few ticks ahead arrives that many ticks early.
 *
 * <p>Samples are eased in so a late packet does not jerk the bees, the clock never runs backwards,
 * and it stops a little past the last tick heard, so the bees freeze together with a frozen server.
 * Lives in {@code commons} only so it can be tested; the client is its only user.
 */
public class BeeClock {

    private static final double NANOS_PER_TICK = 50_000_000;
    /**
     * Weight of a new sample, so the estimate follows the server over about ten heartbeats.
     */
    private static final double SAMPLE_WEIGHT = 0.1;
    /**
     * A sample further off than this means the estimate is lost, so it jumps instead of easing.
     */
    private static final double RESYNC_TICKS = 20;
    /**
     * How far past the last tick heard the clock may run before it waits for the server.
     */
    private static final double MAX_LEAD_TICKS = BeeClockPayload.INTERVAL_TICKS + 5;

    private boolean synced;
    /**
     * Server tick minus local tick.
     */
    private double offset;
    private int lastHeardTick;
    private double lastTick = Double.NEGATIVE_INFINITY;

    /**
     * @return whether a server tick was heard, without which {@link #now(long)} means nothing
     */
    public boolean isSynced() {
        return synced;
    }

    /**
     * @param serverTick the tick the server stamped on a payload
     * @param nanoTime   {@link System#nanoTime()} when the payload was handled
     */
    public void onServerTick(int serverTick, long nanoTime) {
        double sample = serverTick - nanoTime / NANOS_PER_TICK;
        if (synced && Math.abs(sample - offset) <= RESYNC_TICKS) {
            offset += (sample - offset) * SAMPLE_WEIGHT;
        } else {
            offset = sample;
            synced = true;
        }
        lastHeardTick = serverTick;
    }

    /**
     * @param nanoTime {@link System#nanoTime()} now
     * @return the estimated server tick, fractional
     */
    public double now(long nanoTime) {
        double tick = Math.min(nanoTime / NANOS_PER_TICK + offset, lastHeardTick + MAX_LEAD_TICKS);
        if (tick > lastTick) {
            lastTick = tick;
        }
        return lastTick;
    }

}
