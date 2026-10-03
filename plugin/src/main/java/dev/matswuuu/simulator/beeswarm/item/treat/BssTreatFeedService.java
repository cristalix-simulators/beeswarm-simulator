package dev.matswuuu.simulator.beeswarm.item.treat;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeFeedConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.Optional;

/**
 * Feeds a treat to a bee and writes {@link BeeSwarmPlayer.BeeEntry#getBond()}.
 *
 * <p><b>This is the class the wave was for.</b> {@code bond} has been read since Task 8 and written by
 * nothing in {@code plugin/src/main}: {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#getBond()}
 * clamps it, {@code getLevel()} calls {@link BeeUtil#getBeeLevel(long)}, and
 * {@link BeeUtil#getSpeed(int, boolean)} turns that level into the step size. So bee level — and
 * through it the arrival rate, and through that the whole {@code rate × t × step} economy three
 * earlier rounds spent on the tick-rate spike — has been a <b>constant</b>. Every bee has been level 1
 * since the port began. A treat is what makes it move, and this is the writer.
 *
 * <p>The monolith's writer was three methods on {@code BeeService}:
 *
 * <pre>{@code
 *   public long getFeedXp(User gamePlayer, Bee bee, Treat treat) {
 *       var bond = treat.getBond();
 *       var favoriteTreats = bee.getBeeType().getColor().getFavoriteTreats();
 *       if (favoriteTreats.contains(treat.getName())) {
 *           bond *= beeConfiguration.getFavouriteTreatMultiplier();
 *       }
 *       return getFeedXp(gamePlayer, bond);
 *   }
 *
 *   public long getFeedXp(User gamePlayer, long baseBond) {
 *       var statMap = gamePlayer.getStatMap();
 *       return Math.round(baseBond * statMap.getValue(StatName.BOND_TREATS));
 *   }
 *
 *   public void feed(User gamePlayer, Bee bee, Treat treat, long amount) {
 *       ... gifting ...
 *       var bond = getFeedXp(gamePlayer, bee, treat);
 *       feedBee(gamePlayer, bee, bond * amount);
 *   }
 *
 *   public void feedBee(User gamePlayer, Bee bee, long bond) {
 *       increaseBond(bee, bond);
 *       hiveSlotService.updateSlot(gamePlayer, bee);
 *       questService.updateProgress(gamePlayer, QuestRequirement.RAISE_BEE_LEVEL);
 *   }
 * }</pre>
 *
 * <p>All of that arithmetic is here, verbatim, with the same order of operations — favourite
 * multiplier first, then {@code BOND_TREATS}, then {@code Math.round}, then the multiplication by
 * {@code amount}.
 *
 * <h2>The gifting block is NOT here, and it is the one exclusion</h2>
 *
 * <p>{@code feed}'s opening lines were: gift unconditionally for {@code ItemName.STAR_TREAT}; otherwise,
 * if {@code canBeGiftedWithTreat(beeType.getRarity())} and the treat is a favourite and
 * {@code amount / getTreatGiftAmount() >= RandomUtils.nextDouble(0, 1)} with {@code treatGiftAmount =
 * 8000}, gift. Every branch ends in {@code giftBee(user, bee, bee, true)}, which sets a {@code boolean}
 * on the bee and merges {@code beeType.getGiftedBonus()} into the player's stat map.
 *
 * <p><b>None of it is reachable on this platform.</b> {@link BeeSwarmPlayer.BeeEntry} is a frozen
 * document element holding {@code type}, {@code level} and {@code bond}; there is nowhere for a
 * {@code gifted} flag to live, and {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#isGifted()} is
 * a constant {@code false} for exactly that reason. {@code treat-giftable} and
 * {@code treat-gift-amount} are therefore not in {@code simulator.beeswarm.bee.feed} either — see
 * {@link BssBeeFeedConfig}. The wave that adds a {@code gifted} field to the entry brings all three
 * numbers back, and the two constants it needs are already written down in the monolith's {@code bee.yml}.
 *
 * <p><b>And there is no rarity gate, unlike the jelly.</b> The monolith's {@code feed} had none —
 * feeding a SECRET bee was the fastest route to level 44 and it was allowed — so this slice adds no
 * empty rarity set to hold that place. {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService}'s {@code availableRarities}
 * check is a real gate with a real consequence and that is the only one.
 *
 * <h2>Bond is NOT normalised, and that is a decision rather than an omission</h2>
 *
 * <p><b>The write does not clamp bond to a level boundary, and
 * {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#getBond()} keeps clamping on read only.</b>
 * Three reasons, and the third is the one that decides it:
 *
 * <ol>
 *   <li><b>There is no boundary to normalise to.</b> {@link BeeUtil#BOND_PER_LEVEL} is a step function
 *       of <em>total accumulated</em> bond — 0, 10, 27, 73, 197 … — and {@link BeeUtil#getBeeLevel(long)}
 *       is {@code floorEntry}, not a division. Bond is not a per-level residue, so there is no residue
 *       to carry and nothing for a normalisation to strip.</li>
 *   <li><b>Rounding to the nearest threshold would DE-level the bee.</b> Subtracting the level's own
 *       threshold from 197 turns {@code getBeeLevel(197) = 5} into {@code getBeeLevel(0) = 1}. A
 *       "normalisation" here is not a normalisation, it is a deletion of four earned levels, and it
 *       would fire on {@code star-treat} — 1000 bond, one treat, level 21.</li>
 *   <li><b>The only real hazard is overflow, and saturating is what the monolith already
 *       achieved.</b> The monolith wrote {@code bee.getBond() + b} on a {@code long}, which wraps to a
 *       negative past 2^63, and its own {@code Bee.getBond()} then answered {@code Long.MAX_VALUE} for
 *       any negative field. So an overflow in the monolith was <em>already</em> observable as "this bee
 *       is at maximum bond" — the difference is only that the wrapped negative went to the database,
 *       which is precisely what {@code ServerBee}'s javadoc says it chose not to do. This writes
 *       {@link Long#MAX_VALUE} instead of wrapping, so the field is never negative and the two agree by
 *       construction.</li>
 * </ol>
 *
 * <p>The same argument applies to the multiplication by {@code amount}, and both are pinned by
 * {@code BssTreatWiringTest.aFeedSaturatesRatherThanWrappingARollbackOfBond}.
 *
 * <h2>{@link BeeSwarmPlayer.BeeEntry#getLevel()} is written too, and it must be</h2>
 *
 * <p>The entry persists <b>both</b> a bond and a level: {@code BeeSwarmPlayerDocument} stores both,
 * because the level is the snapshot a player's UI reads and a curve change must not silently rewrite
 * every existing bee. {@code bond} is authoritative and {@code level} is derived — so a writer that
 * moved one and not the other would desynchronise them, and the next save would persist the stale one.
 * {@link #feed} therefore writes both from the same bond, which is also the only thing that keeps
 * {@code BeeEntry#copy()} — which copies all three fields — honest.
 *
 * <h2>What it does not do: it consumes nothing</h2>
 *
 * <p>DOC DRIFT, corrected by the hive-slot slice. This paragraph used to say: <em>"{@code feed}
 * returns the bee it fed, and the <b>caller</b> subtracts the treats from the stack — which is
 * exactly how the monolith split it: {@code GamePlayerUseTreatEventListener} called
 * {@code beeService.feed(...)} and the {@code UserUseSlotItemEvent} loop around it did the inventory
 * arithmetic."</em>
 *
 * <p><b>The second half of that was never true.</b> The monolith's
 * {@code GamePlayerHiveSlotItemUseMessageListener} fired
 * {@code new UserUseSlotItemEvent<>(user, item, -amount, index, byteBuf)} and then called
 * {@code hiveSlotMenu.open(...)}. {@code ItemAmountChangeEvent.amount} is a non-final {@code long}
 * with a setter, so the protocol was plainly "a listener writes the change back" — and none of the
 * event's three listeners ever did. They read {@code getAmount()} (this one for
 * {@code Math.abs(...)}) and none assigned it. {@code BeeService.feed} does not consume the treat
 * either: it logs, rolls the gift, and adds bond. So a treat fed through a hive slot was used and
 * not spent.
 *
 * <p>The first half stands and is why this paragraph still exists: {@code feed} returns the bee and
 * the caller owns the stack. What changed is that there is now a caller — see
 * {@link dev.matswuuu.simulator.beeswarm.hive.slot.HiveSlotItemUseListener}, which is the three
 * monolith listeners collapsed onto a platform payload listener — and it consumes nothing, because
 * the monolith consumed nothing.
 *
 * <p><b>The mechanism the old paragraph described does exist, on the platform, and it is not what it
 * said.</b> {@link dev.matswuuu.simulator.game.CountableItem} arithmetic is real: a partial spend
 * subtracts from {@code getQuantity()}. But {@code SimulatorPlayerService.takeItem} is
 * <em>not</em> the thing that subtracts — it removes the whole stack, because the inventory's own
 * {@code removeItem} is a {@code Multimap.remove} that never looks at a quantity. The subtraction
 * lives one layer up, in the protected {@code UseItemHandler.takeItem}, which this project does not
 * extend; {@link dev.matswuuu.simulator.beeswarm.hive.slot.HiveSlotItemUseListener#charge} is that
 * method transcribed, and its comment says which direction its comparison goes. Calling
 * {@code takeItem} to spend three of a player's forty treats would destroy all forty.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes a player's roster and reads a player's stat value, so it belongs on whatever thread
 * the feeding payload runs on — which is the main thread, because {@code PayloadListener}s do.
 * Nothing here may be reached from the injected {@code executor}, which {@code AGENTS.md} reserves for
 * I/O and database writes.
 */
@Slf4j
public class BssTreatFeedService {

    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;
    private final ConfigSupplier<BssBeeFeedConfig> feed;

    /**
     * @param beeTypes the catalogue a fed bee's species resolves against. A SUPPLIER rather than a
     *                 bound bean, for {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts}'s
     *                 reason: {@code ConfigurationService} rebinds a prefix into a fresh instance on
     *                 every {@code reload()}, so a captured bean would freeze the colour lookup at
     *                 boot. Read per feed here so a {@code /sim reload} that re-colours a species is
     *                 visible on the next bite
     * @param feed     the favourite-treat multiplier. Same reason, same supplier
     */
    public BssTreatFeedService(ConfigSupplier<BssBeeTypeConfig> beeTypes,
                               ConfigSupplier<BssBeeFeedConfig> feed) {
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
        this.feed = Objects.requireNonNull(feed, "feed");
    }

    /**
     * The bond {@code amount} of {@code treat} adds to the bee at {@code beeIndex}, and writes it.
     *
     * <p>The monolith's {@code feed(user, bee, treat, amount)} and nothing else: no gifting (see the
     * class comment), no quest progress ({@code quest/} is frozen and quests are
     * {@code deferred | later}), no slot packet ({@code mod} is a twelve-line stub).
     *
     * @param beeIndex the roster index, which is the hive slot — the same integer
     *                  {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts} is asked about
     * @return the entry that was fed, with its bond and level both advanced, or
     *         {@link Optional#empty()} if the feed was <b>refused</b> — in which case nothing was
     *         written and the caller must not consume the treat
     */
    public Optional<BeeSwarmPlayer.BeeEntry> feed(BssTreat treat, BeeSwarmPlayer player,
                                                  int beeIndex, long amount) {
        if (treat == null) {
            return Optional.empty();
        }
        if (amount <= 0) {
            // The monolith took Math.abs(event.getAmount()), so a zero fed nothing and a negative fed
            // its absolute value. Refusing both is the honest reading: a client that sends a negative
            // count is a client whose state is wrong, and feeding on its absolute value would hide
            // that instead of surfacing it.
            log.warn("Refused to feed {} treats to bee {} of {}: the amount is not positive.",
                    amount, beeIndex, player.getId());
            return Optional.empty();
        }
        if (beeIndex < 0 || beeIndex >= player.getBees().size()) {
            log.warn("Refused to feed {} treats to bee {} of {}: their roster holds {}.",
                    amount, beeIndex, player.getId(), player.getBees().size());
            return Optional.empty();
        }
        BeeSwarmPlayer.BeeEntry entry = player.getBees().get(beeIndex);
        BssBeeType beeType = this.beeTypes.get().getBeeTypesByName().get(entry.getType());
        if (beeType == null) {
            // requireByName would throw, and this is a per-press path; the same "refuse and say why"
            // shape BssEggHatchService uses for a certain egg naming a type configs/bee.yml has lost.
            log.warn("Refused to feed {} treats to bee {} of {}: simulator.beeswarm.bee declares no "
                    + "bee type named '{}'.", amount, beeIndex, player.getId(), entry.getType());
            return Optional.empty();
        }

        long bondPerTreat = bondPerTreat(treat, beeType, player);
        long added = saturatingMultiply(bondPerTreat, amount);
        long total = saturatingAdd(Math.max(entry.getBond(), 0L), added);
        entry.setBond(total);
        // The level is a DERIVED snapshot and both are persisted, so it moves with the bond. See the
        // class comment; a writer that set one and not the other would leave BeeEntry#copy() honest
        // and the player's document lying.
        entry.setLevel(BeeUtil.getBeeLevel(total));
        log.debug("Fed bee {} of {} with {} x '{}' for {} bond; it is now {} bond at level {}.",
                beeIndex, player.getId(), amount, treat.getName(), added, total, entry.getLevel());
        return Optional.of(entry);
    }

    /**
     * The monolith's two {@code getFeedXp} overloads, in one place, with the same order.
     *
     * <p>{@code treat.bond}, times {@code favouriteTreatMultiplier} when the treat is one of this
     * bee's colour's favourites, times {@code BOND_TREATS}, rounded.
     *
     * <p><b>{@code BOND_TREATS} is read BARE, and that is the monolith's own arithmetic.</b>
     * {@code Math.round(baseBond * statMap.getValue(StatName.BOND_TREATS))} with a declared
     * {@code defaultValue: 1.0}. This platform's {@code percent} convention is {@code 1 + value} and
     * {@code BOND_TREATS} is declared {@code type: flat} in {@code stat-monolith.yml}, so there is
     * nothing to add in either direction — but the bare read is why one treat is worth its bond at the
     * shipped default, and applying {@code 1 + value} would halve or double every feed. Same reasoning
     * as {@code GOO}, {@code CONVERT_RATE} and {@code CAPACITY_MULTIPLIER}; see
     * {@link BeeStatNames}.
     *
     * <p><b>Public since the hive-slot slice, and for one caller.</b> It was package-visible for the
     * same reason {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts#amount} was: the one piece
     * of arithmetic in this class with no other caller, and asserting the curve against numbers that do
     * not have to travel through a whole feed is how the multiplier and the bare stat read get pinned
     * independently of the roster. It now has a second caller —
     * {@link dev.matswuuu.simulator.beeswarm.hive.slot.BeeFeedModalRequestListener}, in another
     * package, showing a player what one treat is worth before they spend it — which is exactly the
     * preview {@code BeeService.getFeedXp(gamePlayer, bee, treat)} existed for in the monolith. The
     * name is unchanged so the existing tests still address it.
     *
     * @throws IllegalStateException if {@code BOND_TREATS} is not registered. It is in
     *                               {@link BeeStatNames#allRequired()}, so
     *                               {@link dev.matswuuu.simulator.beeswarm.stat.StatRegistry#validate}
     *                               fails the boot naming it before a server ever exists — which is
     *                               the answer to the concern that a {@code getStatValue} throw comes
     *                               from inside a loop. This is not a loop, and the name cannot be
     *                               missing at runtime
     */
    public long bondPerTreat(BssTreat treat, BssBeeType beeType, BeeSwarmPlayer player) {
        long bond = treat.getBond() == null ? 0L : treat.getBond();
        if (beeType.getColor().isFavoriteTreat(treat.getName())) {
            bond = saturatingMultiply(bond, this.feed.get().getFavouriteTreatMultiplier());
        }
        return Math.round((double) bond * player.getStatValue(BeeStatNames.BOND_TREATS).toDouble());
    }

    /**
     * {@code a + b}, saturating at {@link Long#MAX_VALUE} rather than wrapping.
     *
     * <p>The idiom is the standard one: an addition overflows exactly when both operands share a sign
     * that the result does not, which is what {@code ((a ^ sum) & (b ^ sum)) < 0} says — and on
     * overflow the two operands <em>must</em> share a sign, so {@code a < 0} is enough to tell an
     * underflow from an overflow and the two saturate in opposite directions.
     *
     * <p>Underflow is unreachable from {@link #feed}, which adds two non-negative numbers — bond is
     * {@code @PositiveOrZero}, the multiplier is {@code @PositiveOrZero} and {@code BOND_TREATS} has
     * {@code minValue: 0.0} — but it is handled rather than ignored, because a helper that answers
     * {@link Long#MAX_VALUE} for an underflow would hand a player a maxed bee, which is the exact
     * failure the whole method exists to prevent.
     *
     * <p>Why saturate at all: {@code ServerBee.getBond()} clamps a negative field to
     * {@link Long#MAX_VALUE} anyway, so a wrap here would be invisible in play and visible in the save
     * file — and the monolith's {@code Bee.getBond()} laundered exactly that negative into a permanent
     * {@code Long.MAX_VALUE} on the way to Mongo. Writing the max is the same observable answer with a
     * field that means it.
     */
    static long saturatingAdd(long a, long b) {
        long sum = a + b;
        if (((a ^ sum) & (b ^ sum)) >= 0) {
            return sum;
        }
        return a < 0 ? Long.MIN_VALUE : Long.MAX_VALUE;
    }

    /**
     * {@code a * b}, saturating at {@link Long#MAX_VALUE} rather than wrapping, for
     * {@link #saturatingAdd}'s reason.
     *
     * <p>{@link Math#multiplyHigh} gives the high 64 bits of the 128-bit product, so overflow is
     * detected by asking whether they are the sign-extension of the low word: {@code 0} for a
     * non-negative product and {@code -1L} for a negative one. Java 20 added
     * {@code multiplyHigh}; this project is 25, and it returns a {@code long} — narrowing it to an
     * {@code int} would compare the wrong number and declare every small product an overflow.
     *
     * <p>Reachable, not theoretical: {@code star-treat} is 1000 bond, the favourite multiplier is 2
     * and {@code BOND_TREATS} is a stat a player can raise, so {@code 1000 × 2 × stat × amount}
     * crosses 2^63 without anything unusual happening.
     */
    static long saturatingMultiply(long a, long b) {
        if (a == 0L || b == 0L) {
            return 0L;
        }
        long product = a * b;
        long high = Math.multiplyHigh(a, b);
        boolean overflowed = high == 0L ? product < 0 : (high != -1L || product >= 0);
        return overflowed ? Long.MAX_VALUE : product;
    }

}
