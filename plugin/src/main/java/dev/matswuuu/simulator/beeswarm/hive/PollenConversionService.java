package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.perk.BssPerk;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.BssLeaderboardKey;
import dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * Turns the pollen a player has gathered into honey. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.hive.PollenConversionService}, minus the two side effects the
 * platform has no equivalent for yet (guide requirement, i18n message) and with the other two
 * (quest event, leaderboard write) rewired onto {@link CollectionProgressBridge}. See "What is not
 * here" below.
 *
 * <h2>{@code CONVERT_RATE} is a MULTIPLIER, and that contradicts its declared type</h2>
 *
 * <p>The monolith declared {@code CONVERT_RATE} as {@code type: percentage} with
 * {@code default-values: 1} and used it as {@code value *= CONVERT_RATE} — a plain multiplier, so
 * {@code 1} meant "the hive processes a bee's whole production" and {@code 0.5} meant half of it.
 * The {@code percentage} type was display only: the monolith's {@code PercentageStat} rendered
 * {@code value * 100} with a {@code %%} suffix and did nothing else with it.
 *
 * <p>This platform's {@code percent} type is <b>not</b> a multiplier, and {@code stat.yml} says so
 * at the top of the file: {@code StatHolder.calculate(value, NAME)} returns {@code value * statValue},
 * so a caller wanting a bonus must apply {@code 1 + value} itself. Read bare, which is what
 * {@link #convert} does and what the monolith did, {@code CONVERT_RATE} keeps its original
 * multiplier meaning and the stat screen keeps agreeing with it: a screen showing {@code 50%} means
 * half the production converts. Applying {@code 1 + value} here would instead make a screen
 * reading {@code 0%} convert everything, and the {@code maxValue: 10.0} cap mean {@code x11}.
 *
 * <p><b>The default is the monolith's, and that is what makes the reading unambiguous.</b>
 * {@code stat.yml} originally shipped {@code CONVERT_RATE: defaultValue: 0.0} — a placeholder, since
 * a zero rate makes every conversion produce nothing — and was corrected to the monolith's
 * {@code 1}. At {@code 1} the bare multiply and the {@code 1 + value} reading differ by exactly a
 * factor of two, so the choice is no longer arguable from a default: the monolith multiplied by the
 * raw value, and so does this. Do not "fix" it to {@code 1 + value}.
 *
 * <h2>{@link #convert} returns the honey it paid, and that is the only number a caller needs</h2>
 *
 * <p>The monolith returned {@code void} and every effect was a side effect. Returning the amount
 * makes the service's own tests assert on the economy directly and gives the caller something it
 * can log or forward; nothing in Wave 1 does, so the value is currently unused outside tests.
 *
 * <h2>{@code honey_speed} is here, and it is a multiplier rather than a stat</h2>
 *
 * <p>The monolith read {@code gamePlayer.getSubscriptions().containsKey("honey_speed") ? 4D : 1D}
 * as the last of {@code CalculationUtil.calculate}'s multipliers, so the {@code 4} scaled the pollen
 * about to be converted and {@code Math.min(pollen, getPollen())} clamped the perked result to the
 * bank. {@link #convert} keeps that order: the multiplication, then the clamp, then the
 * {@code HONEY_PER_POLLEN} payment.
 *
 * <p>It is a {@link BssPerk} constant and not a {@code Stat}, which is a platform constraint rather
 * than a preference: {@code PerkDefinition} has four fields — {@code name}, {@code displayName},
 * {@code description}, {@code textureDisplay} — and no stat, so a perk <em>cannot</em> grant one.
 * Every perk in the monolith was a boolean tested at a call site that then chose a number in Java,
 * and that is the shape the port has. The gather side is the twin of this line and reads the same
 * way; see {@code ServerBeeGatherHandler.pollenPerkMultiplier}. It was a documented omission for
 * two waves ("this platform has no subscription store, so the multiplier is gone rather than
 * faked") and Wave 2's perk slice is what closed it.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li>{@code guideService.completeRequirement(user, "convert-honey", honey)},
 *       {@code new UserCompleteTaskEvent(...)} and
 *       {@code playerService.addLeaderboardData(user, LeaderboardKey.TOTAL_HONEY, honey)}. The last
 *       two are {@link CollectionProgressBridge#recordHoney}, called on the line that banks the
 *       field; the first has no platform counterpart — {@code GuideService} exposes
 *       {@code completeRequirement} only through its own stage handlers, and wiring the guide store
 *       is a guide-wave change. {@code LeaderboardKey} has no Beeswarm instance of its own yet
 *       either, so the criterion names live in {@link BssLeaderboardKey}.</li>
 *   <li>{@code MessageUtil.sendMessage(...)}. There is no i18n layer here and no message utility;
 *       the two user-facing strings the monolith sent on this path are a UI change.</li>
 * </ul>
 *
 * <h2>Running out of pollen stops the hive from inside here</h2>
 *
 * <p>The monolith's {@code convert} ended with a {@code getPollen() < 1} check that cleared the
 * hive. That is kept here, and it is the reason the service needs the controller at all: a player
 * who runs the hive dry while standing in the zone must stop spinning, or the bees orbit forever
 * for nothing.
 */
@Slf4j
public class PollenConversionService {

    /**
     * Below this much pollen the hive stops. The monolith's literal {@code gamePlayer.getPollen() < 1}.
     *
     * <p>It is a pollen threshold, not a honey one, and not the capacity: it is the point at which
     * the leftover is too small for the next spin to be worth anything, and the monolith rounded it
     * away to a clean zero rather than leaving {@code 0.5} in the bank.
     */
    public static final double MINIMUM_POLLEN = 1.0;

    private final BeeEntityController beeEntityController;
    private final CollectionProgressBridge collectionProgress;

    /**
     * {@code collectionProgress} is <b>required</b> for the same reason it is on
     * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}: a second overload that left it out
     * would be a hive that pays honey the player can see and no quest or leaderboard can, which is
     * the invisible defect the monolith's {@code UserCompleteTaskEvent} used to hide behind.
     */
    public PollenConversionService(BeeEntityController beeEntityController,
                                   CollectionProgressBridge collectionProgress) {
        this.beeEntityController =
                Objects.requireNonNull(beeEntityController, "beeEntityController");
        this.collectionProgress = Objects.requireNonNull(collectionProgress, "collectionProgress");
    }

    /**
     * Converts one batch of this bee's production and pays it out as honey. Returns the honey
     * credited, which is zero whenever nothing was converted.
     *
     * <p>The order is the monolith's and matters:
     * <ol>
     *   <li>{@code productionAmount * CONVERT_RATE}, floored at zero — the monolith's
     *       {@code CalculationUtil.calculate} ended with {@code Math.max(0, value)}, which a
     *       negative rate or a negative production can reach;</li>
     *   <li>clamped to the pollen actually in the bank, so a conversion can never overdraw;</li>
     *   <li>converted <em>zero is a no-op</em>, because the monolith's {@code instantConvert} with
     *       {@code bypass = false} returned early and paid nothing. A zero-rate stat therefore
     *       spams nothing and changes nothing;</li>
     *   <li>then the drain-to-zero check, which stops the hive and snaps the remainder to zero.</li>
     * </ol>
     *
     * @param productionAmount the bee's production for this batch — the monolith's
     *                         {@code bee.getProductionAmount()}, resolved by the caller through
     *                         {@link BeeProductionSource} because {@code BeeEntry} has no such
     *                         field and the bee-type config is not ported.
     * @return the honey credited, zero when nothing converted
     */
    public double convert(BeeSwarmPlayer player, double productionAmount) {
        double available = player.getPollen();
        double rate = player.getStatValue(BeeStatNames.CONVERT_RATE).toDouble();
        // honey_speed, in the monolith's position: it scaled the amount that was about to be
        // converted, and the clamp to the bank came AFTER it. Applying it to `rate` instead would
        // be the same multiplication on the same product, so the two are indistinguishable here -
        // but keeping the monolith's order is what makes the clamp's meaning readable: a perked
        // player is still capped by what they actually hold.
        double honeySpeed = BssPerk.honeySpeedMultiplier(player);
        double converted = Math.min(Math.max(0.0, productionAmount * rate * honeySpeed), available);

        double honey = 0.0;
        if (converted > 0.0) {
            honey = converted * player.getStatValue(BeeStatNames.HONEY_PER_POLLEN).toDouble();
            player.setHoney(player.getHoney() + honey);
            // The monolith's playerService.addHoney fired UserCompleteTaskEvent(MAKE_HONEY, honey)
            // and addLeaderboardData(TOTAL_HONEY, honey) from this one line. Inside the guard, after
            // the setter: the bridge reports what was banked, and only what was banked.
            this.collectionProgress.recordHoney(player, honey);
            player.setPollen(Math.max(available - converted, 0.0));
        }

        if (player.getPollen() < MINIMUM_POLLEN) {
            player.setPollen(0.0);
            stopConverting(player);
        }

        return honey;
    }

    /**
     * Turns this player's conversion off.
     *
     * <p><b>A missing handler is warned about, not thrown on.</b> {@code getHandler} returns
     * {@code null} when nothing registered a handler. The monolith dereferenced that immediately;
     * this used to throw a named {@code IllegalStateException} instead, on the argument that an NPE
     * once per bee per spin is a bad way to hear about a wiring bug. That reasoning was wrong about
     * where the failure lands. {@code SafeScheduler.guard} catches {@code Throwable} and logs, so
     * the throw never propagates out of the tick — it aborts the <em>rest</em> of it, which means
     * every other bee and every other player is skipped for that tick, and
     * {@code BeeHiveHandler.handle} never reaches {@code setMovingTowardsPlayer(true)}, leaving the
     * paying bee's spin state half-updated. A wiring bug must not be able to cost a tick, so this
     * logs and returns.
     *
     * <p>The path is unreachable by construction once Task 12 wires the handler: the only caller of
     * {@code convert} is {@code ServerBeeHiveHandler.makeHoney}, so reaching it with no handler
     * registered means the composition root built this service without building the handler. That is
     * worth a loud line in the log and nothing more.
     */
    private void stopConverting(BeeSwarmPlayer player) {
        BeeHiveHandler handler = beeEntityController.getHandler(BeeHiveHandler.class);
        if (handler == null) {
            log.warn("Pollen conversion ran without a registered BeeHiveHandler, so it cannot stop "
                    + "itself; the hive will keep spinning until the player leaves the zone. "
                    + "Construct ServerBeeHiveHandler before the first conversion.");
            return;
        }
        handler.setConverting(player.getId(), false);
    }

}
