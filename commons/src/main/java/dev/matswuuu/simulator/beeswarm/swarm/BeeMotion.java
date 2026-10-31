package dev.matswuuu.simulator.beeswarm.swarm;

import lombok.experimental.UtilityClass;

/**
 * Closed-form bee motion shared by the server and the client.
 *
 * <p>A pose is a pure function of what the server sent and of the server tick. The server
 * evaluates it whenever game logic needs a bee's location, the client on every frame. Nothing
 * here keeps state or integrates velocity, so the result does not depend on how often it is
 * evaluated, and a client that starts late computes the current pose directly.
 *
 * <p>The client runs Java 8 and the server Java 25, so the class is {@code strictfp} and uses
 * {@link StrictMath} only: {@code Math.sin} and friends may differ in the last bit between the two.
 */
@UtilityClass
public strictfp class BeeMotion {

    /**
     * {@code π(3 − √5)}: neighbours in the swarm sit a golden angle apart, so any prefix of the
     * swarm is spread evenly around the owner.
     */
    private final double GOLDEN_ANGLE = 2.399963229728653;
    private final double MIN_RADIUS = 1.4;
    /**
     * The radius grows with {@code sqrt(index)}, so a new bee never moves the others.
     */
    private final double RADIUS_STEP = 0.3;
    private final double MIN_HEIGHT = 0.6;
    private final double HEIGHT_RANGE = 1.4;
    /**
     * The whole ring turns once a minute.
     */
    private final double ORBIT_SPEED = 2 * Math.PI / 1200;
    private final double MAX_DRIFT = 0.5;
    private final double MAX_BOB = 0.25;
    private final double MIN_DRIFT_PERIOD = 40;
    private final double MAX_DRIFT_PERIOD = 100;

    /**
     * Writes where a following bee is relative to its owner's feet.
     *
     * @param seed  the bee's seed
     * @param index the bee's place in the swarm
     * @param tick  the server tick, fractional on the client
     * @param out   receives the x, y and z offsets
     */
    public void follow(long seed, int index, double tick, double[] out) {
        double radius = MIN_RADIUS + RADIUS_STEP * StrictMath.sqrt(index + 0.5);
        double angle = index * GOLDEN_ANGLE + ORBIT_SPEED * tick;
        double height = MIN_HEIGHT + HEIGHT_RANGE * BeeRandom.unit(seed, 0);

        out[0] = radius * StrictMath.cos(angle) + drift(seed, 0, MAX_DRIFT, tick);
        out[1] = height + drift(seed, 1, MAX_BOB, tick);
        out[2] = radius * StrictMath.sin(angle) + drift(seed, 2, MAX_DRIFT, tick);
    }

    /**
     * Smooth back-and-forth along one axis, with amplitude, period and phase drawn from the seed.
     */
    private double drift(long seed, int axis, double maxAmplitude, double tick) {
        long channel = 1 + axis * 3L;
        double amplitude = maxAmplitude * (0.5 + 0.5 * BeeRandom.unit(seed, channel));
        double period = MIN_DRIFT_PERIOD
                + (MAX_DRIFT_PERIOD - MIN_DRIFT_PERIOD) * BeeRandom.unit(seed, channel + 1);
        double phase = 2 * Math.PI * BeeRandom.unit(seed, channel + 2);
        return amplitude * StrictMath.sin(2 * Math.PI * tick / period + phase);
    }

}
