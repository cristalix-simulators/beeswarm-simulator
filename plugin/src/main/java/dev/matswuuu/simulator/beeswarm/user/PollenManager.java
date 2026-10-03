package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import dev.matswuuu.simulator.beeswarm.field.InfinitiveFlowerBlock;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.utils.CalculationUtil;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.StatHolder;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;

import java.util.Collection;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;

/**
 * The single funnel every path to pollen goes through. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.user.PollenManager}, whose {@code collectPollen} is the most
 * load-bearing function in Wave 1: the net, the bees, the walk-gathering passive and every later
 * ability produce pollen by calling it.
 *
 * <h2>The conversion chain runs in a fixed order, and the order is the economy</h2>
 *
 * <p>Each step converts a fraction of what is <em>left</em> and takes it out, so the steps
 * compound:
 *
 * <pre>{@code
 *     honey += pollen * GOO;                            // goo flowers only; pollen NOT taken
 *     honey += pollen * INSTANT_CONVERSION;             pollen -= that;
 *     honey += pollen * INSTANT_<COLOR>_CONVERSION;     pollen -= that;
 *     for each per-call instantStat:                    honey += pollen * stat; pollen -= that;
 *     honey += pollen * GOO_CONVERSION;                 pollen -= that;   // goo flowers only
 *     honey *= HONEY_PER_POLLEN;
 * }</pre>
 *
 * <p>Two properties of that are easy to get wrong and neither is visible in the shape of the code:
 *
 * <ul>
 *   <li><b>{@code GOO} is the only step that does not consume.</b> It is paid <em>on top of</em>
 *       the pollen, which is still collected in full. Every other step trades pollen for honey.
 *       Reading {@code GOO} as one more conversion would make a goo flower worth
 *       {@code (1 + GOO)} instead of the full pollen plus {@code GOO} honey.</li>
 *   <li><b>Every other step runs on the remainder.</b> {@code INSTANT_CONVERSION 0.5} followed by
 *       {@code INSTANT_RED_CONVERSION 0.5} converts {@code 0.5 + 0.25 = 0.75} of the pollen, not
 *       {@code 0.5 + 0.5 = 1.0}. {@code PollenManagerChainTest} pins both.</li>
 * </ul>
 *
 * <h3>Only two of the five positions are actually observable</h3>
 *
 * <p>Worth saying plainly, because the chain reads as though all five orders are load-bearing and
 * a mutation run says otherwise. The four steps that <em>consume</em> — {@code INSTANT_CONVERSION},
 * {@code INSTANT_<COLOR>_CONVERSION}, the per-call {@code instantStats} and {@code GOO_CONVERSION} —
 * compose to a remainder of {@code prod (1 - r_i)} and a honey of {@code 1 - prod (1 - r_i)}. Both
 * are symmetric in the rates, so any permutation of those four produces the identical
 * {@link CollectedPollenData}. They are written in the monolith's order because that is what the
 * monolith did, and {@code PollenManagerChainTest.theRatesThatConsumeDoNotCommute} is the pin on
 * that fact.
 *
 * <p>The two positions that <b>are</b> load-bearing are the two that break the symmetry:
 *
 * <ul>
 *   <li>{@code GOO} first, because it pays on the full trip rather than on what survives it. Move it
 *       after the chain and a 1.4 goo bonus pays on the leftovers instead of the trip.</li>
 *   <li>{@code HONEY_PER_POLLEN} last, because it scales the finished total. Move it into the middle
 *       and the later conversions are paid unscaled.</li>
 * </ul>
 *
 * <p>Both are pinned by absolute numbers in {@code PollenManagerChainTest}. There is no third
 * observable ordering to be had from the return value; making one would mean exposing the
 * intermediate remainder, which is not part of {@link CollectedPollenData}.
 *
 * <h2>Every rate here is a bare multiplier, never {@code 1 + value}</h2>
 *
 * <p>See {@link BeeStatNames}. All six stats in the chain — {@code GOO},
 * {@code INSTANT_CONVERSION}, {@code INSTANT_<COLOR>_CONVERSION}, the per-call {@code instantStats},
 * {@code GOO_CONVERSION} and {@code HONEY_PER_POLLEN} — were multiplied raw by the monolith, so its
 * {@code 0} meant "convert none" and its {@code 1} meant "convert all". Applying this platform's
 * {@code percent} convention ({@code 1 + value}) would invert every one of them: {@code GOO} is
 * declared {@code type: flat} with a default of {@code 1.4}, so {@code 1 + 1.4} pays two and a half
 * times the monolith's amount, and a stat screen reading {@code INSTANT_CONVERSION 0%} would convert
 * <em>everything</em>.
 *
 * <p>They are all read through {@link #getStat}, the one place that layers on a
 * {@link PollenCalculation#getStats(String, double) per-call override} and does nothing else. It
 * reads via {@link BigNumber#toDouble()} and never {@code multiply} — see "The stat cache" below.
 *
 * <h2>Capacity is clamped twice, and both clamps are load-bearing</h2>
 *
 * <p>The monolith checks twice, and the gap between the two checks is where the honey comes from:
 *
 * <ol>
 *   <li><b>Before any conversion</b>, an already-full player is refused outright: the pollen is
 *       snapped to capacity and nothing at all is collected, not even the honey. Skipping this
 *       would let a full player farm honey by holding down the net.</li>
 *   <li><b>After conversion</b>, if {@code held + remaining} overflows, the pollen is snapped to
 *       capacity and the call returns the rejection result. Skipping this would let the player's
 *       pollen go over capacity whenever a conversion lowered it by a fraction.</li>
 * </ol>
 *
 * <p>Honey is credited <em>before</em> the second clamp, so an over-capacity player is paid honey
 * and has their pollen capped. That asymmetry is the monolith's, kept verbatim; it is the reason
 * the second clamp returns the empty result rather than the honey it just paid.
 *
 * <p>Neither clamp applies to an {@link InfinitiveFlowerBlock} — the monolith's
 * {@code !(flowerBlock instanceof InfinitiveFlowerBlock) && ...} — because a field the player
 * cannot empty must not be refused for being full.
 *
 * <h2>A bee may collect from an empty flower; nothing else may</h2>
 *
 * <p>{@code !flowerBlock.hasFlower() && source != PollenSource.BEE} is the monolith's first line
 * and it is a real asymmetry. A bee whose trip pays nothing still flies the trip, so an empty block
 * still costs it the flight; the net striking bare ground does not. Porting it as
 * {@code if (!hasFlower()) return} would make bees abandon barren blocks mid-animation and re-pick,
 * and {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler} measures the
 * cost of exactly that.
 *
 * <p>It is worth being precise about the first half, because the obvious reading of it is wrong:
 * this method never reads {@code POLLEN_COLLECT}. A bee's trip is worth whatever its caller put in
 * the {@link PollenCalculation}, and a zero there — the shipped {@code stat.yml} value of that stat
 * is {@code 0.0}, and it is the net's per-swing stat rather than the bee's — makes the trip worth
 * nothing <em>and still happen</em>. {@link PollenSource#BEE} exempts the bee from the barren-block
 * check so that "nothing came back" is an outcome, not a reason to abandon the animation.
 *
 * <h2>The one payout-arithmetic deviation, and why</h2>
 *
 * <p>The monolith's base was
 * {@code calculation.getFunction().apply(flowerBlock) + flowerBlock.getValue()}. The second term
 * is <b>gone</b>, and it is the only deviation to the arithmetic of what a collection is worth.
 * Two further lines differ from the monolith for reasons of their own — the field-effect boost is
 * gone, and the flower decrease is synchronous rather than posted to the main thread — and both are
 * documented in "What is not here" and under "Threading".
 *
 * <p>That term was a growth-stage index: the monolith's {@code FlowerBlock.value} was an {@code int}
 * in {@code 0..2} read straight off the block's raw data, so the line added between nothing and
 * two pollen to a trip worth one bee's {@code getGatherAmount()} — noise, and nothing depended on
 * it. {@link FlowerBlock#getValue()} on this platform is a {@code double} pollen amount in
 * {@code [0, MAX_VALUE]}, and its {@code 0..2} predecessor exists as
 * {@link FlowerBlock#valueForStage(int)} rather than as a stored field. Adding it would therefore
 * add up to {@code 100} pollen to every trip — a hundred times the monolith's ceiling and about a
 * hundred times a bee's real per-flight amount, so a full flower would pay two or three times what
 * a bee's {@code POLLEN} stat says it is worth.
 *
 * <p>It would also be incoherent against {@link FlowerBlock#decrease(double)}: the base would be
 * credited the flower's whole contents on <em>every</em> trip while the trip only costs it
 * {@link PollenCalculation#DEFAULT_FLOWER_DECREASE}, so the block would mint pollen. The flower's
 * value stays what the monolith's was in spirit — a three-step reservoir that one collection
 * drains — and {@link PollenCalculation#DEFAULT_FLOWER_DECREASE} is what makes that literal.
 *
 * <h2>Never multiply a stat value in place</h2>
 *
 * <p>{@link StatHolder#getStatValue} hands back the <b>cached</b> {@link BigNumber}, not a copy —
 * verified against the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar, where
 * {@code SimulatorPlayer.getStatValue} is a {@code statValueCache.get(name)} and returns it
 * directly. {@link BigNumber}'s arithmetic mutates its receiver, so a read followed by an in-place
 * {@code multiply} would corrupt the player's stat cache for the rest of the session. Every read
 * here goes through {@link BigNumber#toDouble()}; {@code PollenManagerCacheTest} is the pin.
 *
 * <h2>An unregistered stat name throws — but only six of the nine names are guaranteed</h2>
 *
 * <p>The monolith's {@code StatMap.getValue} answered {@code 0} for a name it had never heard of.
 * {@code SimulatorPlayer.getStatValue} throws {@link IllegalStateException} instead, which is the
 * better failure — a silent zero quietly zeroes the economy.
 *
 * <p><b>Six</b> of the names read here are in {@link BeeStatNames#allRequired()}, which
 * {@code StatRegistry.validate} turns into a startup failure when {@code stat.yml} does not declare
 * it: {@code POLLEN}, {@code <COLOR>_POLLEN}, {@code GOO}, {@code INSTANT_CONVERSION},
 * {@code INSTANT_<COLOR>_CONVERSION} (all eight colours) and {@code HONEY_PER_POLLEN}, plus
 * {@code CAPACITY} and the four {@code CRITICAL_*} / {@code SUPER_CRITICAL_*} names. For those a
 * name that cannot be read is a name that cannot reach runtime on a booted server.
 *
 * <p><b>The per-call {@link PollenCalculation#instantStats} are not covered by that.</b> They are
 * caller-supplied, so {@code StatRegistry} has never seen them and the startup check says nothing
 * about them. The monolith's own callers passed {@code INSTANT_BOMB_CONVERSION},
 * {@code INSTANT_FLAME_CONVERSION} and {@code INSTANT_BUBBLE_CONVERSION} — all three <em>are</em> in
 * {@code allRequired()}, so those three abilities will work once ported — but nothing enforces that
 * for a caller who does not.
 *
 * <p>So a later wave passing a name that is neither declared nor registered gets an
 * {@link IllegalStateException} from inside the tick loop, where {@code SafeScheduler.guard} catches
 * it and skips every other bee and player for that tick. The fix belongs with the name, not here:
 * an ability that wants an extra conversion step adds its stat to {@code stat.yml} and grants it
 * through a {@code StatProvider}, the same as any other stat. Deliberately <b>not</b> validated in
 * {@link PollenCalculation#withInstantStats(Collection)}: {@code allRequired()} is a
 * {@code StatRegistry} startup invariant, checking it per call would be a hot-path cost that still
 * could not see whether the <em>player</em> registered the name, and it would reject the arbitrary
 * names the chain's own tests use to prove per-call steps work.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>Not because of Bukkit — this class imports {@link Location} only for the lookup overload and
 * never touches a {@code World} — but because it writes {@code BeeSwarmPlayer}'s {@code pollen}
 * and {@code honey} and {@link FlowerBlock}'s {@code value}, all of which the tick loop and
 * {@link FieldService#regrow(long)} also write. The monolith wrapped the flower decrease in
 * {@code MinecraftServer.SERVER.postToMainThread(...)} because {@code collectPollen} was reachable
 * from the client's AI thread; on this platform the bee chain runs from the server tick, so the
 * post is gone and the call is made inline. See {@link FieldService#regrow(long)} for the same
 * argument applied to the other side.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>The field-effect boost.</b> The monolith computed
 *       {@code 1 + sum(FieldEffectContainer buffs for POLLEN on this field)} and multiplied the base
 *       pollen by it. {@code SimulatorPlayer} has no effects store — an aura or a booster arrives
 *       as a {@code StatProvider}, which is not the same thing — so there is no boost to read and
 *       the multiplier list is gone rather than faked at {@code 1}.
 *       {@link CalculationUtil#applyMultipliers} is the seam it comes back through.</li>
 *   <li><b>{@code PlayerCollectPollenEvent} — halved, and now fired.</b> The monolith fired a
 *       <em>cancellable</em> Bukkit event between the second capacity clamp and the pollen payout,
 *       and <b>seven</b> listeners hooked it. <b>The notification is here</b>, at that exact line, and
 *       <b>the cancellation hook is not</b>: {@link #notifyCollectionListeners} returns nothing, this
 *       method never consults a listener, and nothing on this platform can cancel a collection. The
 *       two gathering-passive listeners —
 *       {@link dev.matswuuu.simulator.beeswarm.flame.FlameCollectPollenListener} and
 *       {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleCollectPollenListener} — are ported and
 *       wired through it, which is why {@link dev.matswuuu.simulator.beeswarm.flame.FlameConfiguration}'s
 *       {@code redBeeMultiplier} and
     *       {@code giftedRedBeeMultiplier} finally have a reader.
     *
     *       <b>Four of the seven are now ported and three are not.</b> The <b>sprout</b> ({@link
     *       dev.matswuuu.simulator.beeswarm.field.sprout.SproutCollectPollenListener}) arrived with its
     *       slice and is what brought {@link PollenCollection#pollen()} back; the <b>ant challenge</b>
     *       ({@link dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengePollenListener}) arrived
     *       with this one's, and <b>its cancellation turned out to be redundant on the pollen side</b>
     *       rather than load-bearing: {@code ant} is the one {@link
     *       dev.matswuuu.simulator.beeswarm.field.FieldColor#INFINITIVE} field, so the {@code
     *       !infinitive} guard on the payout line below already stops arena pollen reaching a player,
     *       and {@link dev.matswuuu.simulator.beeswarm.field.InfinitiveFlowerBlock#decrease} already
     *       stops it draining the block.
     *
     *       <p>What the cancellation also did, and what did <b>not</b> survive, is one line of effect: a
     *       cancelled collection returned the empty {@link CollectedPollenData}, whose {@code source()}
     *       is {@code null}, so {@code ServerBeeGatherHandler}'s {@code collected.source() != null} test
     *       declined and a bee gathering on the arena spawned no flame and no bubble. It does now,
     *       because an arena collection is an accepted one. {@link
     *       dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService}'s class comment is the
     *       long form.
     *
     *       <p>The three still absent arrive with their abilities: the soul ability, the random-item
     *       field, and the flower tornado's token harvest. The quest and leaderboard half is {@link
     *       CollectionProgressBridge}, whose four {@code UserCompleteTaskEvent}s collapse into one
     *       resource credit and whose per-colour leaderboard write becomes two criteria.</li>
 *   <li><b>The {@code addHoney} task event.</b> The monolith's
 *       {@code playerService.addHoney(user, honey)} was not just a setter: it also fired
 *       {@code UserCompleteTaskEvent(MAKE_HONEY, honey)} and wrote
 *       {@code addLeaderboardData(TOTAL_HONEY, honey)}. Both are now
 *       {@link CollectionProgressBridge#recordHoney}, called on the line below that banks the
 *       field, and the same hook covers
 *       {@link dev.matswuuu.simulator.beeswarm.hive.PollenConversionService}'s own payout — which is
 *       why the two are written the same way. The {@code addLeaderboardData} call had no
 *       counterpart at all: this platform has no such method, and
 *       {@code ru.cristalix.core.statistic.IPlayerStatisticService#addStatistic} is what stands in
 *       for it.</li>
 *   <li><b>The two mod packets</b>, {@code SEND_CURSOR_MESSAGE} and
 *       {@code COLLECT_POLLEN_FLOWER_BLOCK}. There is no {@code ModTransferManager} on this
 *       platform and no {@code BssChannel} yet; they are the client-facing half of a Wave 3 change.
 *       They are the only consumers of the {@code crit} flag and of the pre-conversion pollen
 *       amount, which is why neither survives as a field on {@link CollectedPollenData}.</li>
 *   <li><b>{@code guideService.completeRequirement(user, "collect-pollen", ...)}</b> — the
 *       shipped {@code guide.yml} declares no such requirement, and wiring the guide store is a
 *       quest-wave change. Same reasoning as {@code PollenConversionService}.</li>
 *   <li><b>The bulk {@code collectPollen(Collection<FlowerBlock>, Calculation, Bee, AbstractAbility)}
 *       overload</b>, which needs both {@code Bee} and {@code AbstractAbility}. Neither is ported.
 *       It was the only caller of {@link CollectedPollenData#setMetadata}.</li>
 * </ul>
 *
 * <h2>The constructor takes three arguments, and the third is the one that matters</h2>
 *
 * <p>The monolith's took four — {@code playerService}, {@code fieldService}, {@code vipService},
 * {@code guideService} — of which {@code playerService} is now {@link BeeSwarmPlayer}'s own
 * setters plus {@link CollectionProgressBridge}, {@code vipService} only ever sent an info message
 * on the unported bulk overload, and {@code guideService} is not ported. The {@link Random} is what
 * {@link CalculationUtil#crit(Random, StatHolder, BigNumber)} already takes, and it is a parameter
 * for the same reason it is one there: {@code CRITICAL_CHANCE} and {@code SUPER_CRITICAL_CHANCE} are
 * read as probabilities, and a test that could not fix the roll could not assert an exact pollen
 * total.
 */
@Slf4j
public class PollenManager {

    /**
     * The listeners a collection notifies, before {@link #setCollectionListeners(Consumer)} has
     * been called: one named constant, so "is anything wired?" is a comparison rather than a
     * {@code null} check at the fire site.
     *
     * <p>{@link #hasCollectionListeners()} exists because the alternative is a
     * {@code collectionListeners == null} test somewhere in a test, and a default that silently
     * swallows every notification is the "green build, green suite, no income" defect this class's
     * own {@link #collectionProgress} parameter was made non-nullable to rule out. Nothing here can
     * be observed from the outside until the composition root wires it, so the constant is the
     * honest place for the question.
     */
    public static final Consumer<PollenCollection> NO_COLLECTION_LISTENERS = collected -> {
    };

    private final FieldService fieldService;
    private final Random random;
    private final CollectionProgressBridge collectionProgress;

    /**
     * The monolith's {@code PlayerCollectPollenEvent} listener set, flattened into one
     * {@link Consumer}. {@link #NO_COLLECTION_LISTENERS} until wired, never {@code null}.
     *
     * <p>Not a constructor parameter, and the reason is a genuine cycle rather than a preference:
     * both listeners reach {@link dev.matswuuu.simulator.beeswarm.flame.FlameService} and
     * {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleService}, and both of those take a
     * {@code PollenManager} because a flame and a bubble pay back through this class. The composition
     * root therefore cannot build this at the point it builds the funnel, and the setter is the
     * answer — the same one {@link dev.matswuuu.simulator.beeswarm.flame.FlameService#setLifetimeMultiplier(double)}
     * already is for a collaborator wired further down the same method.
     */
    private Consumer<PollenCollection> collectionListeners = NO_COLLECTION_LISTENERS;

    /**
     * {@code collectionProgress} is <b>required</b>, and deliberately so.
     *
     * <p>There is no one-argument overload and no nullable bridge. A second constructor that left
     * it out would be a collection path that banked pollen and honey and reported neither — green
     * build, green suite, no income — which is the defect class this port has been bitten by
     * repeatedly, and which is exactly what the monolith's Spring listener was invisible about. Six
     * call sites pass one; the test fixtures pass a recording one.
     */
    public PollenManager(FieldService fieldService,
                         Random random,
                         CollectionProgressBridge collectionProgress) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.random = Objects.requireNonNull(random, "random");
        this.collectionProgress = Objects.requireNonNull(collectionProgress, "collectionProgress");
    }

    /**
     * Installs the listeners an accepted collection notifies — the monolith's
     * {@code event.callEvent()}, with the listener list instead of the bus.
     *
     * <p>Called once, by {@link dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule}, after the
     * flame and bubble services exist. Replacing rather than adding is deliberate: there is one
     * consumer shape in this repository — a composed lambda — and a method that accumulated
     * listeners would be the registry this project has refused nine times.
     *
     * @throws NullPointerException on {@code null}, because a null here would be a collection that
     *                              pays out and notifies nobody, which is the failure this seam
     *                              exists to be visible about
     */
    public void setCollectionListeners(Consumer<PollenCollection> collectionListeners) {
        this.collectionListeners = Objects.requireNonNull(collectionListeners, "collectionListeners");
    }

    /**
     * Whether anything has been wired into {@link #setCollectionListeners(Consumer)}.
     *
     * <p>Identity against {@link #NO_COLLECTION_LISTENERS} rather than a {@code != null} test,
     * because the field is never null — so a reader asking "is the passive chain wired?" gets an
     * answer about the <em>wiring</em> and not about a field's initial value.
     */
    public boolean hasCollectionListeners() {
        return this.collectionListeners != NO_COLLECTION_LISTENERS;
    }

    /**
     * Notifies the listeners, and <b>swallows anything one of them throws</b>.
     *
     * <p>Bukkit's {@code callEvent} logs a throwing listener and carries on to the next one, and
     * swallowing is the part of that which is reproduced rather than a courtesy: the call sits
     * between the second capacity clamp and the pollen payout, so a listener that propagated would
     * decide whether a player was paid at all. That is precisely the "the money path depends on a
     * plugin" shape this repository refuses.
     *
     * <p><b>One difference from {@code callEvent}, stated rather than hidden.</b> Bukkit could carry
     * on to the <em>next listener</em>; a single composed {@link Consumer} is one unit, so a throw
     * costs the rest of <em>this</em> one. Preserving Bukkit's granularity exactly would mean a
     * {@code List<Consumer<PollenCollection>>} iterated here, and a registry is the invisible second
     * place behaviour could appear from that this repository has refused nine times. Two listeners,
     * neither of which writes any state the other reads, is the whole of what is lost — and the
     * sprout listener that made this record wider is a third, which reads the field's sprout and
     * writes nothing the other two touch.
     *
     * <h2>The contract, and what replaces the monolith's {@code Cancellable}</h2>
     *
     * <p><b>A collection listener must not change the player's pollen, their honey or the flower's
     * value.</b> Everything {@link #collectPollen(BeeSwarmPlayer, FlowerBlock, PollenSource, PollenCalculation)}
     * does after this line is {@code player.setPollen(player.getPollen() + remaining)} plus
     * {@link CollectionProgressBridge#recordPollen}, so a listener that wrote to the player would
     * change what the player is paid. The monolith's answer to that was {@code Cancellable}, which
     * gave seven listeners a veto over a payout; there is no veto here, so the obligation is a rule
     * and {@code PollenManagerNotificationTest} pins the payout from both sides — with a listener
     * attached and without one — rather than taking any listener's word for it.
     *
     * @param pollen the trip's worth <b>before</b> the conversion chain, which is the monolith's
     *               {@code notConvertedPollen}. Read through {@link BigNumber#toDouble()}, a pure
     *               read of a value nothing later mutates, and it is what
     *               {@link PollenCollection#pollen()} carries so a sprout can grow by it. It is
     *               <b>not</b> what reached the player: that is the post-conversion remainder this
     *               method returns.
     */
    private void notifyCollectionListeners(BeeSwarmPlayer player, FlowerBlock flowerBlock,
                                          double pollen) {
        try {
            this.collectionListeners.accept(new PollenCollection(player, flowerBlock, pollen));
        } catch (RuntimeException e) {
            log.error("A pollen-collection listener threw for player {} on the flower at {}; the "
                    + "collection itself is unaffected", player.getId(), flowerBlock.getPosition(), e);
        }
    }

    /**
     * The monolith's location overload: resolves the flower block first and collects only if there
     * is one.
     *
     * <p>It returns nothing, so a location with no flower is indistinguishable from a collection
     * that paid nothing. The monolith had the same signature and the same gap; the callers that
     * care — the heart wave and the walk-gathering passive — both want the amounts, and the
     * {@link FlowerBlock} overload below is what they should use.
     */
    public void collectPollen(BeeSwarmPlayer player,
                              Location location,
                              PollenSource source,
                              double collected) {
        FlowerBlock flowerBlock = this.fieldService.getFlowerBlock(location);
        if (flowerBlock != null) {
            collectPollen(player, flowerBlock, source, collected);
        }
    }

    /** The monolith's four-argument overload: a fixed amount and no extra conversion steps. */
    public CollectedPollenData collectPollen(BeeSwarmPlayer player,
                                             FlowerBlock flowerBlock,
                                             PollenSource source,
                                             double collected) {
        return collectPollen(player, flowerBlock, source, PollenCalculation.fixed(collected));
    }

    /** The monolith's five-argument overload, for a caller that adds instant-conversion stats. */
    public CollectedPollenData collectPollen(BeeSwarmPlayer player,
                                             FlowerBlock flowerBlock,
                                             PollenSource source,
                                             double collected,
                                             Collection<String> instantStats) {
        return collectPollen(player, flowerBlock, source,
                PollenCalculation.fixed(collected).withInstantStats(instantStats));
    }

    /**
     * The monolith's {@code collectPollen}, ported.
     *
     * @param flowerBlock the flower to collect from. It is resolved through {@link FieldService},
     *                    and a block that belongs to no field is a rejection — so a hand-built
     *                    {@code FlowerBlock} is never collectable on its own
     * @return what the call produced, or {@link CollectedPollenData#CollectedPollenData()} for
     * every rejection, in which case {@link CollectedPollenData#source()} is {@code null}
     */
    public CollectedPollenData collectPollen(BeeSwarmPlayer player,
                                             FlowerBlock flowerBlock,
                                             PollenSource source,
                                             PollenCalculation calculation) {
        if (!flowerBlock.hasFlower() && source != PollenSource.BEE) {
            return new CollectedPollenData();
        }

        Field field = this.fieldService.getField(flowerBlock);
        if (field == null) {
            return new CollectedPollenData();
        }

        // The monolith's user.getBees().getAmount(), which was getNotNullBees().size() - a count.
        // BEES_AMOUNT is a different number ("how many fly out at once") and is not read here.
        if (player.getBees().size() < field.getBeesRequired()) {
            log.warn("{} collected pollen from field '{}', which needs {} bees and they have {}",
                    player.getId(), field.getName(), field.getBeesRequired(), player.getBees().size());
            return new CollectedPollenData();
        }

        PollenColor flowerColor = flowerBlock.getColor();

        // The base is what the caller says the trip is worth, scaled by the two stat multipliers.
        // PollenManagerChainTest.theFlowersOwnPollenIsNotAddedToThePayout is the pin.
        BigNumber pollen = player.calculate(new BigNumber(calculation.function().apply(flowerBlock)),
                BeeStatNames.POLLEN, BeeStatNames.pollen(flowerColor));
        // Math.max(0, value), the epilogue of the monolith's CalculationUtil.calculate: a negative
        // POLLEN or colour stat reaches it, and CalculationUtil.crit has the same floor on its own.
        pollen = CalculationUtil.crit(this.random, player, pollen);

        flowerBlock.decrease(calculation.flowerDecrease());

        double userPollen = player.getPollen();
        double userCapacity = player.getCapacity();
        boolean infinitive = flowerBlock instanceof InfinitiveFlowerBlock;

        // Clamp one: a full player collects nothing at all, not even honey.
        if (!infinitive && userPollen >= userCapacity) {
            player.setPollen(Math.max(userPollen, userCapacity));
            return new CollectedPollenData();
        }

        double honey = 0D;
        double remaining = pollen.toDouble();
        boolean goo = flowerBlock.containsState(FlowerStateKey.GOO);

        // GOO pays on top of the pollen rather than out of it - the one step that does not consume.
        if (goo) {
            honey += remaining * getStat(player, BeeStatNames.GOO, calculation);
        }

        double converted = remaining * getStat(player, BeeStatNames.INSTANT_CONVERSION, calculation);
        honey += converted;
        remaining -= converted;

        converted = remaining * getStat(player, BeeStatNames.instantConversion(flowerColor),
                calculation);
        honey += converted;
        remaining -= converted;

        for (String instantStat : calculation.instantStats()) {
            converted = remaining * getStat(player, instantStat, calculation);
            honey += converted;
            remaining -= converted;
        }

        if (goo) {
            converted = remaining * getStat(player, BeeStatNames.GOO_CONVERSION, calculation);
            honey += converted;
            remaining -= converted;
        }

        honey *= getStat(player, BeeStatNames.HONEY_PER_POLLEN, calculation);

        if (honey >= 1) {
            player.setHoney(player.getHoney() + honey);
            // Inside the guard and after the setter, so the bridge reports the honey that was
            // banked and only honey that was banked. See CollectionProgressBridge.
            this.collectionProgress.recordHoney(player, honey);
        }

        // Clamp two: the conversion can leave the player over capacity even though the trip itself
        // would have fit. Honey is already paid at this point - see the class comment.
        if (!infinitive && userPollen + remaining > userCapacity) {
            player.setPollen(Math.max(userPollen, userCapacity));
            return new CollectedPollenData();
        }

        // The monolith's three lines here, reduced to one:
        //
        //     var event = new PlayerCollectPollenEvent(gamePlayer, flowerBlock, field,
        //             notConvertedPollen);
        //     event.callEvent();
        //     if (event.isCancelled()) return new CollectedPollenData();
        //
        // BETWEEN THE SECOND CLAMP AND THE PAYOUT, which is where they were and which is the only
        // placement that is not a different event: a notification above clamp two would tell a
        // listener about a collection the player is about to be refused, and one below the payout
        // would tell it about a collection already banked. Neither reaches the pollen or honey the
        // player is about to be paid either way - see notifyCollectionListeners for the contract -
        // but the LINE is the monolith's and a listener reading the flower will find it drained
        // exactly once, not twice.
        //
        // The cancellation half is gone and that is the deliberate half: nothing here reads a
        // verdict, so a collection cannot be vetoed.
        //
        // `pollen.toDouble()` is the monolith's `notConvertedPollen` - the trip's worth before the
        // chain above traded any of it away, and NOT the `remaining` that reached the player. It is
        // a pure read: nothing between the assignment on line 453 and here mutates `pollen`, and
        // `toDouble()` does not mutate its receiver. PollenManagerNotificationTest pins the payout
        // over raw double bits with the sprout listener attached, so "pure read" is asserted rather
        // than promised.
        notifyCollectionListeners(player, flowerBlock, pollen.toDouble());

        if (remaining >= 1 && !infinitive) {
            player.setPollen(player.getPollen() + remaining);
            // Post-conversion remainder, not the trip's BigNumber: this is the amount that reached
            // the bank, and the !infinitive half is why an infinite reservoir credits no pollen.
            this.collectionProgress.recordPollen(player, flowerColor, remaining);
        }

        return new CollectedPollenData(honey, remaining, source);
    }

    /**
     * One rate from the conversion chain: the player's stat for {@code statName} plus this call's
     * override, read <b>bare</b>. See the class comment for why none of them is {@code 1 + value}.
     *
     * <p>{@link BigNumber#toDouble()}, never an in-place {@code multiply}: the value
     * {@link StatHolder#getStatValue} hands back is the player's cache entry.
     */
    private static double getStat(StatHolder player,
                                  String statName,
                                  PollenCalculation calculation) {
        return calculation.getStats(statName, player.getStatValue(statName).toDouble());
    }

}
