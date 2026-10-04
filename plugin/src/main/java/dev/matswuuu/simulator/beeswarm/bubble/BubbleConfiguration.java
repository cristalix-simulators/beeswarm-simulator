package dev.matswuuu.simulator.beeswarm.bubble;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.Duration;
import java.util.Map;

/**
 * The {@code simulator.beeswarm.bubble} config. The monolith's
 * {@code dev.matswuuu.beeswarm.bubble.configuration.BubbleConfiguration}.
 *
 * <p>The prefix is the one {@code tools/migrate-configs} had already reserved for
 * {@code beeswarm/bubble.yml}, whose key path is the bare {@code beeswarm.bubble}; the checklist row
 * moved from {@code deferred | later} to {@code migrated | 3} in the same commit as this class.
 *
 * <h2>Every number is boxed and bounded, for {@link FlameConfiguration}'s reason</h2>
 *
 * <p>An absent key must be a {@code reload()} failure naming the prefix, not a silent zero — and on
 * this subsystem a silent zero is not a cosmetic defect: a {@code lifetime} of {@code 0} makes every
 * bubble die on the sweep that created it, paying nothing, with no diagnostic anywhere.
 *
 * <h2>Four keys rather than six, and the two that are gone</h2>
 *
 * <p>The monolith's bean declared six numbers. {@code redBeeMultiplier} and
 * {@code giftedRedBeeMultiplier} were not among them — those are the <em>flame's</em>, and they are
 * the reason this file and {@code flame.yml} are not interchangeable: the two subsystems pay
 * differently for the same flower.
 *
 * <p>What a bubble declares and a flame does not is the <b>gift</b>: a bubble's bee-spawned
 * multiplier is {@code level × beeLevelMultiplier} <em>plus</em> {@code giftedBlueBeeMultiplier}
 * when the bee is gifted, where the flame has no gift term at all on that path. Both multipliers
 * are carried here because {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#isGifted()} is a
 * constant {@code false} until the gifting wave lands, and dropping them now would mean the gifting
 * wave had to edit a config file rather than read it. See {@link BubbleService} for the line that
 * switches them on.
 *
 * <h2>{@code patchesCollect: 29} reaches much further than the flame's {@code 9}</h2>
 *
 * <p>Both are counts and both go through {@link dev.matswuuu.simulator.beeswarm.util.PatchUtil}:
 * {@code 9} is a perfect square and yields a radius-1 disc of five blocks, {@code 29} is not and
 * yields a radius-2 disc of thirteen plus four more at distance three. That is the monolith's
 * arithmetic and it is not a typo to be corrected — a bubble is meant to be the wide, one-shot,
 * high-value gather and a flame the narrow, four-seconds-long one.
 */
@Data
public class BubbleConfiguration {

    /**
     * What one pop is worth before any stat, by the flower's colour.
     *
     * <p>{@code RED: 4, WHITE: 6, BLUE: 8} in the shipped file — deliberately the mirror image of
     * the flame's {@code RED: 4, WHITE: 2, BLUE: 1}. A flame pays most in red pollen and least in
     * blue; a bubble does the opposite. Carried as the monolith's {@code Map}, so a colour it does
     * not declare is a refusal rather than a zero — see {@link BubbleService#pollenPer}.
     */
    @NotEmpty
    private Map<@NotNull PollenColor, @PositiveOrZero Integer> pollenPerColor = Map.of();

    /**
     * How long one bubble survives before it pops anyway. {@code PT4S} in the shipped file —
     * ISO-8601, because this platform binds {@link Duration} through Jackson and {@code 4s} is
     * Spring's relaxed spelling, not {@code java.time}'s.
     */
    @NotNull
    private Duration lifetime = Duration.ofSeconds(4L);

    /**
     * How many blocks around itself a bubble pops over — a <em>count</em>, not a radius. See the
     * class comment for why {@code 29} is not a radius and what it becomes.
     */
    @PositiveOrZero
    private Integer patchesCollect = 29;

    /**
     * The chance an eligible bee gathering spawns a bubble, read bare and compared with a uniform
     * roll. {@code 0.25} in the shipped file.
     *
     * <p>{@link BubbleService#getGatherSpawnProbability()} multiplies this by the service's own
     * spawn-probability multiplier, which is why this is the only one of the two subsystems whose
     * probability is not read straight from config. That multiplier is {@code 1} in practice: the
     * rain handler that used to write it went with the phenomenon system, so the product is this
     * value until something writes the other one again.
     */
    @PositiveOrZero
    private Double gatherSpawnProbability = 0.25D;

    /** What a <em>gifted</em> blue bee adds on top of its level term. {@code 0.15} in the file. */
    @PositiveOrZero
    private Double giftedBlueBeeMultiplier = 0.15D;

    /**
     * What one level of the gathering bee is worth. {@code 0.05} in the shipped file, half the
     * flame's — and it multiplies the same six-to-eight times the config pays, so a bubble's floor
     * is already higher than a flame's ceiling.
     */
    @PositiveOrZero
    private Double beeLevelMultiplier = 0.05D;

}
