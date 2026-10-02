package dev.matswuuu.simulator.beeswarm.phenomenon.configuration;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The rain's declaration: it lasts ten minutes, it cannot run beside a draught, and while it is on a
 * bubble is almost twice as likely to appear and every flower regrows sooner. The monolith's
 * {@code dev.matswuuu.beeswarm.phenomenon.configuration.RainPhenomenon}, minus its {@code effect}
 * field — see the exclusions below.
 *
 * <p>Rain is the only phenomenon with <b>two</b> independent ported effects, and they are in two
 * different packages: {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleService}'s spawn
 * probability and {@link dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData} on every flower
 * in the game. That is why it is the phenomenon whose handler has the most collaborators, and why
 * {@link dev.matswuuu.simulator.beeswarm.natural.RainPhenomenonHandler} is where the field-freezing
 * consequences are written down.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RainPhenomenon extends Phenomenon {

    /** The monolith's {@code "rain"}, and the key it has in {@code probability}. */
    public static final String ID = "rain";

    /**
     * What one bubble's gather-spawn chance is multiplied by while it rains. {@code 1.8} in the
     * shipped file.
     *
     * <p>Read by {@link dev.matswuuu.simulator.beeswarm.natural.RainPhenomenonHandler} and written
     * into {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleService#setSpawnProbabilityMultiplier(double)},
     * which multiplies it against {@code simulator.beeswarm.bubble}'s own
     * {@code gatherSpawnProbability} on every eligible gathering. So the shipped numbers mean one
     * bubble per four eligible gatherings normally and one per 2.2 while it rains.
     *
     * <p>{@code @PositiveOrZero} rather than {@code @Positive} for
     * {@link DraughtPhenomenon#getFlameLifetimeMultiplier()}'s reason: a multiplier may be zero, which
     * stops the spawns, and this is a multiplier and not a probability.
     */
    @NotNull
    @PositiveOrZero
    private Double bubbleSpawnProbabilityMultiplier = 1.8D;
}