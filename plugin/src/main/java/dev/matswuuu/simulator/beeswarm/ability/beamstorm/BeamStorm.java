package dev.matswuuu.simulator.beeswarm.ability.beamstorm;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code beam-storm}: the one ability in the catalogue whose whole payload is two integers.
 * Ported from the monolith's {@code hive.bee.ability.beamstorm.BeamStorm}.
 *
 * <p>{@code baseAmount} and {@code perLevel} are read by the monolith's
 * {@code GamePlayerCollectBeamStormTokenListener}, which paid {@code baseAmount + perLevel ×
 * beeLevel} pollen to every player who was inside a beam when the token was collected. That
 * listener is one of the eighteen token listeners and needs {@code BeamStormManager} on the client
 * plus {@code TokenService} on this side, so neither the reading nor the paying is here.
 *
 * <p>What makes the class worth porting anyway is that those two numbers are the ability, and a
 * balance pass that could not see them would have to re-derive them from the monolith. It also has
 * no buffs, no mobs and no client state, so it is the one ability whose <em>data</em> will be
 * complete when Wave 3 arrives — only the arithmetic that consumes it is missing.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BeamStorm extends AbstractAbility {

    /** Pollen per beam, before the bee level. {@code 25} in the monolith's file. */
    private int baseAmount;

    /** Pollen added per bee level. {@code 2}. */
    private int perLevel;

    /**
     * {@code baseAmount + perLevel * beeLevel}, written out here rather than left to the listener,
     * so the two numbers and the line between them are the same artefact. The monolith folded it
     * into the listener as a one-liner.
     */
    public int pollen(int beeLevel) {
        return baseAmount + perLevel * beeLevel;
    }
}
