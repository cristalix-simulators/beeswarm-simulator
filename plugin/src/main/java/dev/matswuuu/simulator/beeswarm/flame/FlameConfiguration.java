package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.Duration;
import java.util.Map;

/**
 * The {@code simulator.beeswarm.flame} config. The monolith's
 * {@code dev.matswuuu.beeswarm.flame.configuration.FlameConfiguration}, minus its four Spring
 * annotations.
 *
 * <p>The prefix is the one {@code tools/migrate-configs} had already reserved for
 * {@code beeswarm/flame.yml}, whose key path is the bare {@code beeswarm.flame}, so no rule
 * override was needed; the checklist row moved from {@code deferred | later} to
 * {@code migrated | 3} in the same commit as this class.
 *
 * <h2>Every number is boxed and bounded, and that is the convention</h2>
 *
 * <p>{@code @PositiveOrZero} on an {@code Integer}/{@code Double} and {@code @NotNull} beside it,
 * for the reason {@code BssBeeType} and {@code BssItemDefinition} give: on a primitive an absent key
 * is indistinguishable from a literal zero, and {@code reload()} throwing on the first prefix that
 * violates its constraints is the difference between a boot failure naming the file and a server
 * that quietly grows a flame that lasts no time at all.
 *
 * <p>Every bound is at zero, not one, because {@link FlameService} reads each of them bare as a
 * multiplier (see {@link #redBeeMultiplier} and {@link #beeLevelMultiplier}) and the {@code 1} that
 * means "no bonus" is produced by the absence of a perk, not by a config value. A negative would be
 * a subtraction where the monolith had a multiplication.
 *
 * <h2>{@code pollenPerColor} is keyed by {@link PollenColor}, and that is the monolith's own key</h2>
 *
 * <p>The monolith's key type was its nested {@code Field.FlowerColor}. {@link PollenColor} is this
 * repository's copy of the same eight constants
 * ({@code WHITE, RED, BLUE, BOMB, BEE, TOOL, FLAME, BUBBLE}) and is the type the flower's own
 * {@code color} is, so {@code pollenPerColor.get(flowerBlock.getColor())} is the monolith's
 * expression with the right enum. The shipped map declares three of the eight —
 * {@code RED: 4, WHITE: 2, BLUE: 1} — and a flower of any other colour is <b>not</b> an error: it
 * collects nothing, because {@link FlameService} treats a missing entry as absent rather than as
 * zero-and-paid. That is the monolith's {@code Map.get} returning {@code null} into a
 * {@code double} unboxing, which would have thrown; see {@link FlameService#pollenPer} for what
 * happens here instead.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>{@code lifetime}'s multiplier.</b> The monolith's
 *       {@code FlameService.lifetimeMultiplier} defaulted to {@code 1} and was written by
 *       {@code DraughtPhenomenonHandler} from
 *       {@code beeswarm.phenomenon.draught.flame-lifetime-multiplier}. The phenomenon system has
 *       since been removed outright and that handler was the only writer, so the field is carried
 *       on {@link FlameService} at its {@code 1} default and nothing in {@code src/main} changes
 *       it.</li>
 *   <li><b>Everything the client payload needed.</b> {@code SpawnFlamesPayload} carried only the
 *       positions and removal times, all of which {@link Flame} holds.</li>
 * </ul>
 */
@Data
public class FlameConfiguration {

    /**
     * What one collection is worth before any stat, by the flower's colour. See the class comment
     * for the missing-entry behaviour and {@link PollenColor} for the key.
     */
    @NotEmpty
    private Map<@NotNull PollenColor, @PositiveOrZero Integer> pollenPerColor = Map.of();

    /**
     * How long one flame lives. {@code PT4S} in the shipped file — ISO-8601, because this
     * platform binds {@link Duration} through Jackson and {@code 4s} is Spring's relaxed spelling,
     * not {@code java.time}'s.
     */
    @NotNull
    private Duration lifetime = Duration.ofSeconds(4L);

    /**
     * How many blocks around itself a flame collects from — a <em>count</em>, not a radius. See
     * {@link dev.matswuuu.simulator.beeswarm.util.PatchUtil} for why, and note that {@code 9} is a
     * radius-1 disc while {@code 29} is a radius-2 disc plus four blocks: the two shipped values
     * reach genuinely different distances.
     */
    @PositiveOrZero
    private Integer patchesCollect = 9;

    /**
     * The chance an eligible bee gathering spawns a flame, read bare and compared with a uniform
     * roll. {@code 0.1} in the shipped file.
     */
    @PositiveOrZero
    private Double gatherSpawnProbability = 0.1D;

    /**
     * What one ordinary RED bee is worth to a flame spawned by a <em>player</em> collecting pollen,
     * as opposed to by a bee gathering. {@code 0.02} in the shipped file.
     *
     * <p>The two spawn paths are not alternatives to each other: the bee-gathering path scales with
     * the bee's <em>level</em> (see {@link #beeLevelMultiplier}) and the player path sums a flat
     * amount per RED bee the player owns. Both are ported —
     * {@link FlameService#spawnFlame(BeeSwarmPlayer, int, FieldPosition)} for the first and
     * {@link FlameService#spawnFlame(BeeSwarmPlayer, dev.matswuuu.simulator.beeswarm.field.FieldPosition)}
     * for the second, the latter called by
     * {@link dev.matswuuu.simulator.beeswarm.flame.FlameCollectPollenListener}. These two keys were
     * carried with no reader for three slices; the reader is the pollen path's listener.
     *
     * <p>They were carried in the first place because the monolith's config file declared them and
     * dropping the keys would have made a {@code /sim reload} of a correct file a bind failure.
     */
    @PositiveOrZero
    private Double redBeeMultiplier = 0.02D;

    /** The gifted form of {@link #redBeeMultiplier}. {@code 0.04} in the shipped file. */
    @PositiveOrZero
    private Double giftedRedBeeMultiplier = 0.04D;

    /**
     * What one level of the gathering bee is worth. {@code 0.1} in the shipped file.
     *
     * <p>Read bare, so the shipped {@code 0.1} means "a tenth of the config's per-colour amount per
     * level" and a level-1 bee spawns a flame worth a tenth. The monolith multiplied the raw stat
     * value for the same reason every other rate in this game does; see
     * {@link dev.matswuuu.simulator.beeswarm.stat.BeeStatNames} for the standing rule.
     */
    @PositiveOrZero
    private Double beeLevelMultiplier = 0.1D;

    /** The heat a flame gives its owner when they stand in it. */
    @Valid
    @NotNull
    private FlameHeatProperties flameHeat = new FlameHeatProperties();

}
