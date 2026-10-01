package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;

import java.util.Objects;

/**
 * The two per-bee-type amounts, read off {@code simulator.beeswarm.bee} — the monolith's
 * {@code beeType.getGatherAmount()} and {@code beeType.getProductionAmount()}, scaled by bee level.
 *
 * <p><b>This class is what retires {@code UnportedBeeProduction} and
 * {@code UnportedBeeGatherAmount}.</b> Both of those threw on every call, and the hive's throw was
 * the one that made the entire conversion path dead at its last step: Wave 1 built
 * {@code ServerBeeHiveHandler} → {@code PollenConversionService} → {@code player.setHoney}, and the
 * amount it was handed came from a seam with no implementation. Nothing about
 * {@code PollenConversionService} changes here; only the number arriving at it does.
 *
 * <h2>One class, not two, and why</h2>
 *
 * <p>{@link BeeProductionSource} lives in the frozen {@code hive} package and names
 * {@code productionAmount}; {@link BeeGatherAmountSource} lives in {@code bee} and names
 * {@code gatherAmount}. They are separate interfaces because they are two different numbers — a
 * bee's contribution to a hive batch is not what one of its flights is worth — but the monolith read
 * both off <b>one</b> {@code BeeType} record, through one curve, {@code BeeUtil.getAmount}.
 * {@link BeeGatherAmountSource}'s own javadoc says the two "will be answered by one class in the wave
 * that ports the bee types, because the monolith read both off one config entry". This is that wave.
 *
 * <h2>The curve, verbatim, and where it came from</h2>
 *
 * <p>The monolith's {@code BeeUtil}:
 *
 * <pre>{@code
 *   GATHER = 0.1   GATHER_GIFTED = 0.25
 *   PRODUCTION = 2   PRODUCTION_GIFTED = 0.5
 *
 *   getAmount(level, gifted, value, percent, giftedPercent):
 *       var v = value * (1 + percent * level)
 *       if (gifted) v *= (1 + giftedPercent)
 *       return (int) v
 * }</pre>
 *
 * <p>All four constants are here and all four are read. The truncation to {@code int} matters and is
 * kept: a level-1 {@code diamond} bee contributes {@code (int)(250 * 3)} = 750 rather than 750.0,
 * and {@code (int)(52 * 3)} = 156 for {@code vector}. Rounding instead of truncating would move every
 * bee type whose product is fractional, which is most of them.
 *
 * <h2>The level is read from {@link ServerBee}, not recomputed</h2>
 *
 * <p>The monolith scaled by {@code bee.getLevel()}, and {@code ServerBee.getLevel()} is this port's
 * {@code getLevel()} — including its clamp of a negative bond to {@link Long#MAX_VALUE}. So this asks
 * a {@link ServerBee} for its level rather than duplicating {@link BeeUtil#getBeeLevel(long)} and the
 * clamp beside it. That is deliberate: two copies of a curve rule is the shape of bug this project
 * has been bitten by, and a bee that flies at level 43 must be paid at level 43.
 *
 * <h2>It holds a {@link ConfigSupplier}, not a bound catalogue</h2>
 *
 * <p>{@code ConfigurationService} rebinds a prefix into a <b>fresh instance</b> on every
 * {@code reload()}, so a field holding {@link BssBeeTypeConfig} would be pointing at the pre-reload
 * catalogue after {@code /sim reload} and a changed {@code productionAmount} would not take effect
 * until the next boot. Reading {@code beeTypes.get()} per call costs one map lookup on a path that
 * already costs a {@code ServerBee} allocation, and it is what makes a hot-reloaded balance change
 * reach a bee on its next spin.
 *
 * <p>It also means a missing or empty catalogue is a {@code get()} failure naming the prefix rather
 * than a {@code null} dereference inside a tick, which is what {@link BssCertainEggConfig} does for
 * the same reason and with the same supplier.
 *
 * <h2>{@link #isGifted(BeeSwarmPlayer.BeeEntry)} is a constant {@code false}, and why</h2>
 *
 * <p>{@code BeeEntry} is a frozen Jackson document element holding {@code type}, {@code level} and
 * {@code bond}. It has no {@code gifted} field, so there is nowhere for the flag to live, and
 * {@link ServerBee#isGifted()} answers {@code false} for exactly that reason. The two gifted
 * multipliers are therefore carried and read but never applied — the arithmetic is complete, and the
 * one boolean that would switch it on is the gifting wave's. See
 * {@code ServerBee}'s own javadoc for why no income is lost to that today.
 */
public class BeeTypeAmounts implements BeeProductionSource, BeeGatherAmountSource {

    /**
     * {@code BeeUtil.GATHER}: one level adds a tenth of the base gather amount.
     *
     * <p>A level-44 {@code basic} bee therefore gathers {@code (int)(2 * 1 + 2 * 4.4)} = {@code 10},
     * against the monolith's identical {@code (int)(2 * (1 + 0.1 * 44))}.
     */
    public static final double GATHER_PERCENT = 0.1;

    /** {@code BeeUtil.GATHER_GIFTED}. Carried, and read, and never applied. See {@link #isGifted}. */
    public static final double GATHER_GIFTED_PERCENT = 0.25;

    /**
     * {@code BeeUtil.PRODUCTION}: one level adds <b>twice</b> the base production amount, which is
     * twenty times the gather step.
     *
     * <p>This is the number the hive pays by, and the asymmetry with {@link #GATHER_PERCENT} is the
     * monolith's: a level-44 {@code basic} bee produces {@code (int)(20 * 89)} = {@code 1780} and
     * gathers {@code 10}. Level is the game's only progression, and it is overwhelmingly a
     * hive-progression curve.
     */
    public static final double PRODUCTION_PERCENT = 2.0;

    /**
     * {@code BeeUtil.PRODUCTION_GIFTED}. Carried, and read, and never applied. See
     * {@link #isGifted}.
     */
    public static final double PRODUCTION_GIFTED_PERCENT = 0.5;

    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;

    public BeeTypeAmounts(ConfigSupplier<BssBeeTypeConfig> beeTypes) {
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
    }

    /** The catalogue as it is <em>now</em> — a fresh read, so a reload is visible on the next call. */
    BssBeeTypeConfig beeTypes() {
        return this.beeTypes.get();
    }

    /**
     * The bee at {@code beeIndex}'s contribution to one hive batch.
     *
     * @throws IndexOutOfBoundsException if the index names no such bee, and
     *                                   {@link IllegalStateException} if the bee names no such type —
     *                                   both named rather than answered as a silent zero, which is
     *                                   what the whole point of replacing the throw was to avoid
     */
    @Override
    public double productionAmount(BeeSwarmPlayer player, int beeIndex) {
        BeeSwarmPlayer.BeeEntry entry = requireEntry(player, beeIndex);
        BssBeeType beeType = beeTypes().requireByName(entry.getType());
        return amount(entry, beeType.getProductionAmount(), PRODUCTION_PERCENT,
                PRODUCTION_GIFTED_PERCENT);
    }

    /**
     * The bee at {@code beeIndex}'s one completed gathering flight.
     *
     * @throws IndexOutOfBoundsException if the index names no such bee
     * @throws IllegalStateException     if the bee names no such type
     */
    @Override
    public double gatherAmount(BeeSwarmPlayer player, int beeIndex) {
        BeeSwarmPlayer.BeeEntry entry = requireEntry(player, beeIndex);
        BssBeeType beeType = beeTypes().requireByName(entry.getType());
        return amount(entry, beeType.getGatherAmount(), GATHER_PERCENT, GATHER_GIFTED_PERCENT);
    }

    /**
     * The monolith's {@code BeeUtil.getAmount}, in full, over a {@link BeeSwarmPlayer.BeeEntry}.
     *
     * <p>Package-visible rather than private because it is the seam a test asserts the curve against
     * with numbers that do not have to travel through a config file first, and because it is the one
     * piece of arithmetic in this slice with no other caller.
     *
     * @return {@code (int)(value * (1 + percent * level))}, times {@code 1 + giftedPercent} if gifted
     */
    static double amount(BeeSwarmPlayer.BeeEntry entry, int value, double percent,
                         double giftedPercent) {
        int level = new ServerBee(entry).getLevel();
        double v = value * (1 + percent * level);
        if (isGifted(entry)) {
            v *= 1 + giftedPercent;
        }
        return (int) v;
    }

    /**
     * Whether this bee is gifted. Always {@code false}, and the two gifted multipliers above are read
     * on the strength of it.
     *
     * <p>{@code BeeEntry} is frozen and has no such field, so this is a constant for the same reason
     * {@link ServerBee#isGifted()} is one — see that class's comment for why nothing is lost to it
     * today (nothing on this platform can be gifted: the {@code inspire} ability and the bee type's
     * {@code giftedBonus} are both unported, so no bee is ever gifted and there is no multiplier to
     * lose).
     */
    static boolean isGifted(BeeSwarmPlayer.BeeEntry entry) {
        return false;
    }

    private static BeeSwarmPlayer.BeeEntry requireEntry(BeeSwarmPlayer player, int beeIndex) {
        Objects.requireNonNull(player, "player");
        return player.getBees().get(beeIndex);
    }

}