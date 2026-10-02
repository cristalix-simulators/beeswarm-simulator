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
 * beeLevel} pollen to every player who was inside a beam when the token was collected. That listener
 * is one of the sixteen ability collect listeners and is <b>not</b> ported: it needs
 * {@code BeamStormManager} on the client, {@code Field.getRandomFlowerBlock()} to pick where to pay
 * (absent, and {@code field/} is frozen), and a five-argument
 * {@code PollenManager.collectPollen(player, Collection<FlowerBlock>, Calculation, bee, token)}
 * overload that does not exist here ({@code user/} is frozen). So neither the reading nor the paying
 * is here, although {@link #pollen(int)} keeps the arithmetic the listener would have inlined.
 *
 * <p>What makes the class worth porting anyway is that those two numbers are the ability, and a
 * balance pass that could not see them would have to re-derive them from the monolith. The data is
 * complete; only the consumer is missing, and the consumer is reachable the moment a token exists —
 * {@link dev.matswuuu.simulator.beeswarm.token.TokenService} produces and collects one today, and
 * {@code ServerBeeAbilityHandler} is what will produce the first.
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
