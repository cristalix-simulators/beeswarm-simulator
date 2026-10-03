package dev.matswuuu.simulator.beeswarm.quest;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;

/**
 * The seam the port left open: where a collection becomes visible to the platform's quest and
 * leaderboard stores.
 *
 * <h2>What the monolith did here, and what replaced it</h2>
 *
 * <p>The monolith's seventh {@code PlayerCollectPollenEvent} listener,
 * {@code listener.pollen.GamePlayerCollectPollenEventListener}, ran on <b>every</b> gather and
 * fired four to six {@code UserCompleteTaskEvent}s plus a per-colour leaderboard write. Its
 * sibling inside {@code playerService.addHoney} fired a fifth event and a sixth leaderboard
 * write. All of it was a Spring event with roughly thirty listeners and no compile-time
 * relationship to any of them, so the port dropped it silently: both call sites became a bare
 * {@code player.setHoney(...)} and {@code player.setPollen(...)}. This class is what puts the
 * income back.
 *
 * <h2>Why this is not an event bus</h2>
 *
 * <p>There is no {@code UserCompleteTaskEvent} here and nothing resembling one is being
 * reintroduced. The platform already has the mechanism, it is addressed, and it has two
 * implementations. Reproducing a Spring-style bus on top of a system that already ships a targeted
 * one would add a second, invisible way for income to be lost — the exact defect this class exists
 * to close.
 *
 * <h2>What the platform actually offers, and how that was established</h2>
 *
 * <p>{@code RequirementService} has two mechanisms, and only one of them can carry quest progress
 * from here:
 *
 * <ul>
 *   <li><b>State-derived</b> — {@code ResourceRequirement} and {@code RebirthRequirement} read the
 *       player's <em>current</em> value through {@code ResourceRequirementHandler.getCompleted},
 *       which is {@code target.getResource(name).map(GameResource::getValue)}. Nothing has to be
 *       fired: the resource simply has to be there and have risen.
 *       {@code ResourceRequirementHandler} declares {@code PlayerRequirementContext} as its own
 *       context type rather than delegating to one, so it answers for a
 *       {@code QuestRequirementContext} too — {@code BigNumberRequirementHandler.supports} is an
 *       {@code isInstance} check and {@code QuestRequirementContext} extends
 *       {@code PlayerRequirementContext} — with no registration in this repo.</li>
 *   <li><b>Progress-incremented</b> — {@code OpenLootBox}, {@code BuyShopProduct},
 *       {@code JoinEvent}, {@code TalkWithNpc}, {@code TeleportToWorld}, {@code AwakeObject} and
 *       {@code Reborn} all need three things: a
 *       {@code callListeners(context, Requirement.class, new Context(Map.of(...)))} at the pay site,
 *       a registered {@code AbstractRequirementListener} to filter which requirements match, and a
 *       {@code Delegate} that writes into the context's store.</li>
 * </ul>
 *
 * <p><b>The second mechanism used to be a dead end for quests, and stopped being one during the
 * quest slice.</b> This paragraph said, and said at length, that
 * {@code SimulatorModule} registers {@code GuideRequirementDelegateListener} and
 * {@code BattlePassRequirementDelegateListener} but <em>not</em> a
 * {@code QuestRequirementDelegateListener}, so nothing anywhere wrote
 * {@code QuestData.requirementsProgress} and a quest with an {@code open-loot-box} requirement could
 * only ever report zero. That was true of every platform build up to and including the one this
 * repository resolved before the quest slice, and it is <b>no longer true</b>:
 * {@code SimulatorModule.preInit()} now builds {@code new QuestRequirementDelegateListener()} and
 * hands it to six listeners — {@code GuideShop}, {@code OpenLootBox}, {@code GuideAwake},
 * {@code TeleportToWorld}, {@code JoinEvent} and {@code Reborn} — so {@code callListeners} from any
 * of those pay sites credits a quest. {@code BssQuestSystemTest.aProgressIncrementedRequirementNowMovesAQuest}
 * drives the whole chain and fails if it stops.
 *
 * <p><b>What did not change is why this class is still smaller than the monolith's listener.</b>
 * Both mechanisms need a pay site, and there is still only one place here that can call either: the
 * collection funnel and the hive, neither of which is a loot box, a shop purchase, a world teleport, an
 * event join or a rebirth. The eleven progress-incremented requirement types have a <em>writer</em>
 * now and no <em>caller</em> from this game, because the monolith's producers for them were
 * {@code UserCompleteTaskEvent} sites in subsystems that are Wave 3 or unported — and one of them,
 * {@code BUY_ITEM}, is the platform's own {@code ShopService}, not {@code BssShopHandler}, so calling
 * it here would count purchases this game never made. So {@link #recordHoney} credits a resource, and
 * the resource is what a {@code resource} requirement reads. The wiring is unchanged; the reason it is
 * the only wiring has gained a second half.
 *
 * <p>One requirement type remains unsatisfiable no matter who calls: {@code COMPLETE_QUEST} has a
 * registered handler and no registered listener, so its progress store is never written. That is a
 * live trap and it is named, executable, in
 * {@code BssQuestSystemTest.aCompleteQuestRequirementStillHasNoProducer}.
 *
 * <h2>Honey is banked on the player; the counter is credited here</h2>
 *
 * <p>{@code configs/resource.yml} declares two resources, and they are two different questions.
 * {@code honey} is the <b>balance</b> — what the player has, what the shop spends, and what
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer#getHoney()} reads.
 * {@code honey-earned} is the <b>counter</b> — every honey this player has ever been paid, which
 * only ever goes up. {@link #recordHoney} credits the counter and records the leaderboard criterion;
 * the balance is banked by the pay site's own {@code setHoney} call, which is what makes the two
 * the same number rather than two numbers that have to be kept in step.
 *
 * <p><b>Why two resources rather than one.</b> A {@code resource} quest requirement reads a
 * <em>balance</em>: {@code ResourceRequirementHandler.getCompleted} is
 * {@code target.getResource(name).map(GameResource::getValue)}. The monolith's counter for the same
 * number accumulated — {@code UserCompleteTaskEvent(MAKE_HONEY, honey)} only ever went up — so on a
 * single store the day the shop spends honey, a "make ten honey" quest that was complete becomes
 * incomplete again. There is no platform mechanism for the other reading:
 * {@code GameResourceDefinition} has no monotonic flag, and of the thirteen
 * {@code dev.matswuuu.simulator.requirement.config.Requirement} subtypes
 * ({@code AwakeObject}, {@code BigNumber}, {@code BuyShopProduct}, {@code CompleteQuest},
 * {@code GoToPoint}, {@code JoinEvent}, {@code Location}, {@code OpenLootBox}, {@code Rebirth},
 * {@code Reborn}, {@code Resource}, {@code TalkWithNpc}, {@code TeleportToWorld}) only
 * {@code ResourceRequirement} can be driven from a collection, and only {@code BigNumberRequirement}
 * under {@code ResourceRequirement} reads a resource at all. So a {@code MAKE_HONEY} line on this
 * platform <b>must</b> name a resource nothing ever subtracts from, and that is
 * {@link #HONEY_EARNED_RESOURCE}.
 *
 * <p><b>A quest asking for a balance is still a legitimate quest</b>, and {@code quest.yml}'s
 * shipped requirement names {@code honey} on purpose. "Have 1000 honey" and "have made 1000 honey"
 * are different lines of the tree, and the second one is the one that needs the counter. Both are
 * readable now.
 *
 * <p><b>What the monolith's pollen resources are still missing</b> is unchanged from the previous
 * revision of this class: the six per-colour and goo {@code resource} requirements its quest tree
 * declared need one cumulative resource each, and inventing their numbers here would be inventing
 * balance. The leaderboard criteria cover the same ground for display, and
 * {@code BssLeaderboardKey} is the place that says so.
 *
 * <h2>What is credited is what the player received, never what the trip was worth</h2>
 *
 * <p>The call sites are the ones that already decided the payout, and they are guarded by the same
 * conditions that guard {@code setHoney} and {@code setPollen}. That is why the hooks sit inside
 * the existing {@code if}s rather than at the end of the method, and it is load-bearing twice:
 *
 * <ul>
 *   <li><b>Honey is paid on a rejected collection.</b> The second capacity clamp refuses the pollen
 *       and returns the empty {@code CollectedPollenData} — but the honey was banked before it. A
 *       bridge that fired off the return value would miss that income entirely, and a player at
 *       capacity would silently stop earning.</li>
 *   <li><b>Pollen is not banked for an infinitive flower.</b> The {@code !infinitive} guard means
 *       the pollen of an infinite reservoir converts to honey and then vanishes, so crediting it
 *       would rank a player on pollen they never held.</li>
 * </ul>
 *
 * <p>So {@link #recordPollen} takes the <em>post-conversion remainder</em> and not the trip's
 * {@code BigNumber}. The remainder is what lands in the bank, and on every collection that
 * converts anything it is the smaller of the two — a board counting the pre-conversion total would
 * rank players on a number that exists nowhere else in the game.
 *
 * <h2>Colour survives the funnel, but only as a local</h2>
 *
 * <p>{@code PollenManager} reads {@code flowerBlock.getColor()} into a local and uses it for
 * {@code <COLOR>_POLLEN} and {@code INSTANT_<COLOR>_CONVERSION} before the method returns.
 * {@link dev.matswuuu.simulator.beeswarm.user.CollectedPollenData} does <b>not</b> carry it: the
 * record is {@code (honey, pollen, source, metadata)} and it was ported verbatim. So a caller
 * reading the return value cannot know which flower paid, and the bridge is called from inside the
 * method for exactly that reason. Nothing was added to the record — the colour is available where
 * it is needed, and widening a ported value type to carry a field no caller reads is a change with
 * no consumer.
 *
 * <h2>What is not here, and is a quest-tree question rather than a wiring one</h2>
 *
 * <p>The monolith fired six events per collection. This bridge writes three criteria and one
 * resource. The rest were {@code COLLECT_<COLOR>_POLLEN_FROM_FIELD},
 * {@code COLLECT_ANY_POLLEN_FROM_FIELD}, and the goo pair {@code COLLECT_GOO_FROM_FIELD} /
 * {@code COLLECT_GOO}. Each of those is a <b>separate line of the quest tree</b> — a node counting
 * a narrower thing — not a second counter for the same collection, and each needs its own
 * cumulative resource for the same reason {@link #HONEY_EARNED_RESOURCE} needs one. Naming them
 * would be inventing balance, and a counter nothing names is a field nothing reads.
 *
 * @see dev.matswuuu.simulator.beeswarm.user.PollenManager the pollen pay site
 * @see dev.matswuuu.simulator.beeswarm.hive.PollenConversionService the hive pay site
 */
@Slf4j
public class CollectionProgressBridge {

    /**
     * The monotonic honey counter: every honey this player has ever been paid, and the name a
     * {@code MAKE_HONEY} quest's {@code resourceName} must use to see a total rather than a
     * balance.
     *
     * <p>See the class comment for why a balance cannot serve that purpose, and
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer#HONEY_RESOURCE} for the balance
     * this one sits beside.
     *
     * <p>Like that constant, a bare string nothing in the compiler ties to the YAML: a rename in
     * {@code configs/resource.yml} leaves this crediting a resource no player holds, which
     * {@link #creditResource} then reports by name on every collection. The shipped file declares
     * {@code - name: honey-earned} and {@code initialResources: {honey-earned: 0}}, which is what
     * makes {@code SimulatorPlayerInitializer} hand every player a zeroed counter on login — so the
     * credit cannot reach the missing-resource path in production.
     */
    public static final String HONEY_EARNED_RESOURCE = "honey-earned";

    private final LeaderboardWriter leaderboardWriter;
    private final Executor executor;

    public CollectionProgressBridge(LeaderboardWriter leaderboardWriter, Executor executor) {
        this.leaderboardWriter = Objects.requireNonNull(leaderboardWriter, "leaderboardWriter");
        this.executor = Objects.requireNonNull(executor, "executor");
    }

    /**
     * Reports pollen the player has just banked, to the flower's own colour criterion and to the
     * any-colour one.
     *
     * <p>Two writes from one call, deliberately: the monolith credited both on every collection,
     * and a player who only ever gathered one colour would otherwise be invisible on the overall
     * board. Same amount to both, so the two criteria can never disagree about what a collection
     * was worth.
     *
     * @param color  the flower collected from — the only colour the funnel knows at this point
     * @param pollen the amount banked, post-conversion. Never the pre-conversion total
     */
    public void recordPollen(SimulatorPlayer player, PollenColor color, double pollen) {
        write(player.getId(), BssLeaderboardKey.pollen(color), pollen);
        write(player.getId(), BssLeaderboardKey.ANY_POLLEN, pollen);
    }

    /**
     * Reports honey the player has just been paid: credits the {@link #HONEY_EARNED_RESOURCE}
     * counter, which is what a {@code MAKE_HONEY} quest requirement reads, and records the
     * {@link BssLeaderboardKey#TOTAL_HONEY} criterion.
     *
     * <p><b>The balance is not credited here.</b> {@code PollenManager} and
     * {@code PollenConversionService} each bank it on the line above with
     * {@code player.setHoney(player.getHoney() + honey)}, and that call now writes the
     * {@code honey} resource itself. Crediting {@code honey} again from here would pay every
     * collection twice, silently, with no exception and no log — which is the defect class this port
     * keeps meeting, and the reason the two honey stores were collapsed rather than kept in step.
     * See {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer}.
     *
     * <p>The counter credit is a {@link BigNumber} add touching nothing outside the player, so it
     * is inline on the main thread. Only the Mongo write is handed to the executor.
     *
     * <p>Both call sites gate on their own conditions before reaching here — {@code honey >= 1} in
     * the funnel, {@code converted > 0} in the hive — so this is not re-gating, and a sub-unit
     * amount is credited rather than dropped. That is not an oversight: the hive pays honey for any
     * positive conversion, so a floor here would silently discard small but real income the
     * player's own balance has already received — and unlike the balance, a counter cannot be
     * reconstructed, because nothing else records it.
     *
     * @param honey the amount banked, never a pre-multiplier total
     */
    public void recordHoney(SimulatorPlayer player, double honey) {
        creditResource(player, HONEY_EARNED_RESOURCE, honey);
        write(player.getId(), BssLeaderboardKey.TOTAL_HONEY, honey);
    }

    /**
     * Adds to a named resource, or says loudly that the resource is not declared.
     *
     * <p><b>Logged, not thrown, and the reasoning is the one
     * {@code PollenConversionService.stopConverting} already makes.</b>
     * {@code addResource(String, BigNumber)} reaches {@code requireResource} and throws
     * {@link IllegalStateException} for a name no player holds. From inside the collection funnel
     * that lands in {@code SafeScheduler.guard}, which catches and logs — so the player loses this
     * collection's income <em>and</em> every other bee and player is skipped for the tick. A
     * missing resource is a {@code resource.yml} defect, and a defect in a file should cost a log
     * line, not the tick.
     *
     * <p>{@code error} rather than {@code warn} because this is unreachable in production — the
     * initializer seeds every declared resource — so reaching it means the shipped config and
     * {@link #HONEY_EARNED_RESOURCE} disagree, which is a fact a human has to fix.
     */
    private void creditResource(SimulatorPlayer player, String resourceName, double amount) {
        if (player.getResource(resourceName).isEmpty()) {
            log.error("Player {} holds no '{}' resource, so {} honey was not credited to the quest "
                            + "store. Add a resource named '{}' to configs/resource.yml: "
                            + "SimulatorPlayerInitializer seeds every declared resource on login, so a "
                            + "player without one is a config that does not declare it.",
                    player.getId(), resourceName, amount, resourceName);
            return;
        }
        player.addResource(resourceName, new BigNumber(amount));
    }

    /**
     * The executor hop, and the only place this class is asynchronous.
     *
     * <p>{@code LeaderboardService} ranks through {@code MongoPlayerStatisticService}, so a write
     * is a Mongo round trip. Doing it inline would stall the server tick for every player on the
     * server, not just the one who collected — hence the injected {@code executor}, which
     * {@code AbstractModule} builds as a virtual-thread pool and which is documented as being for
     * I/O and database writes.
     */
    private void write(UUID playerId, String criterion, double amount) {
        executor.execute(() -> {
            try {
                leaderboardWriter.add(playerId, criterion, amount);
            } catch (RuntimeException e) {
                // The pollen and honey were banked before this ran. Letting the exception out
                // would abort the collection that produced the income and cost the whole tick, so
                // a board that quietly stops updating is the cheaper failure.
                log.error("Leaderboard criterion '{}' was not recorded for player {}",
                        criterion, playerId, e);
            }
        });
    }

}
