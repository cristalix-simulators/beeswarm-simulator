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
 * <p><b>The second mechanism is a dead end for quests, and that is the finding that shaped this
 * class.</b> {@code SimulatorModule.registerBeans()} registers
 * {@code GuideRequirementDelegateListener} and {@code BattlePassRequirementDelegateListener}, and
 * registers {@code QuestRequirementContext.HANDLER} into a dozen handlers — so a quest's progress
 * is <em>readable</em> — but there is no {@code QuestRequirementDelegateListener}, and nothing
 * anywhere writes {@code QuestData.requirementsProgress}. The only three implementors of
 * {@code AbstractRequirementListener.Delegate.addProgress} in the whole platform are the guide
 * state and the two battle pass stores. A quest with an {@code open-loot-box} requirement is a
 * requirement that can only ever report zero, and no amount of calling {@code callListeners} from
 * a game would change that, because the listener that would store the number has no quest delegate
 * to store it into.
 *
 * <p>So {@link #recordHoney} credits a resource, and the resource is what a {@code resource}
 * requirement reads. That is the whole wiring, and it is why this class is smaller than the
 * monolith's listener.
 *
 * <h2>Honey is credited to a resource, and pollen is not — and the frozen config is why</h2>
 *
 * <p>{@code configs/resource.yml} is frozen for this wave and declares exactly one resource,
 * {@code honey}. There is no pollen resource, and inventing one is not an option: a
 * {@code ResourceRequirement} naming an undeclared resource reads {@code orElse(BigNumber.ZERO)}
 * and would report zero progress forever, which is the silent failure this class exists to stop.
 * So pollen goes to the leaderboard criteria — where the monolith credited it anyway, per colour —
 * and honey goes to <em>both</em>. When {@code resource.yml} is unfrozen, a {@code pollen} entry
 * and a {@link #POLLEN_RESOURCE} constant are a two-line change here, and every collection already
 * passes through the method that would carry it.
 *
 * <h2>There are two stores for honey, and they are not redundant</h2>
 *
 * <p>{@code BeeSwarmPlayer.honey} is a field on the player document. The {@code honey}
 * {@code GameResource} is an entry in the platform's inventory document. Both now hold the number,
 * and that is a real duplication:
 *
 * <ul>
 *   <li>The field is what the economy reads. {@code getHoney()} is what the funnel and the hive add
 *       to, and it is what the shop will spend. Replacing it is a persistence change with nothing
 *       to gain while nothing spends honey.</li>
 *   <li>The resource is what the platform's own machinery reads. A {@code resource} requirement
 *       has no other input, and the shop and the loot box price everything in resources
 *       ({@code GameResourceCurrencyAdapter}, {@code SimulatorPlayerService} line 143). Honey is
 *       the game's currency, so the currency belongs where the platform looks for currencies.</li>
 * </ul>
 *
 * <p>They collapse into one when the shop wave lands, by making {@code getHoney()} read the
 * resource and dropping the field. Until then this class keeps them in step on the same line that
 * banks the field, which is the only place that knows both happened, and
 * {@code CollectionProgressBridgeTest} pins that they agree.
 *
 * <h2>And that is a semantic difference from the monolith, stated plainly</h2>
 *
 * <p>{@code UserCompleteTaskEvent(MAKE_HONEY, honey)} accumulated: the counter only ever went up.
 * A {@code resource} requirement reads a <b>balance</b>, so the day the shop spends honey, a "make
 * ten honey" quest that was complete becomes incomplete again. That is the platform's mechanism
 * used as designed, not a fault in this wiring, and the fix is a monotonic counter resource — which
 * is a {@code resource.yml} entry, which is frozen. Nothing spends honey today
 * ({@code subtractResource} is reachable only from the shop and the loot box, neither ported), so
 * the two readings coincide right now and the test pins that they do.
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
 * a narrower thing — not a second counter for the same collection, and a {@code resource}
 * requirement can only be satisfied by a resource the platform declares. They need cumulative
 * resources in a {@code resource.yml} that is frozen for this wave, and inventing the numbers now
 * would put made-up balance into config.
 *
 * @see dev.matswuuu.simulator.beeswarm.user.PollenManager the pollen pay site
 * @see dev.matswuuu.simulator.beeswarm.hive.PollenConversionService the hive pay site
 */
@Slf4j
public class CollectionProgressBridge {

    /**
     * The {@code GameResource} a honey credit lands on, and the name a quest's
     * {@code resourceName} must use to see it.
     *
     * <p>This string is a <b>contract with {@code configs/resource.yml}</b> and nothing in the
     * compiler holds the two together: a rename there leaves this crediting a resource no player
     * has, which {@link #creditResource} then reports by name on every collection. The shipped
     * file declares {@code - name: honey} and {@code initialResources: {honey: 0}}, which is what
     * makes {@code SimulatorPlayerInitializer} hand every player a zeroed {@code honey} resource
     * on login — so the credit cannot reach the missing-resource path in production.
     */
    public static final String HONEY_RESOURCE = "honey";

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
     * Reports honey the player has just been paid: credits the {@link #HONEY_RESOURCE} resource,
     * which is what a {@code resource} quest requirement reads, and records the
     * {@link BssLeaderboardKey#TOTAL_HONEY} criterion.
     *
     * <p>The resource credit is a {@link BigNumber} add touching nothing outside the player, so it
     * is inline on the main thread. Only the Mongo write is handed to the executor.
     *
     * <p>Both call sites gate on their own conditions before reaching here — {@code honey >= 1} in
     * the funnel, {@code converted > 0} in the hive — so this is not re-gating, and a sub-unit
     * amount is credited rather than dropped. That is not an oversight: the hive pays honey for any
     * positive conversion, so a floor here would silently discard small but real income the
     * player's own balance has already received.
     *
     * @param honey the amount banked, never a pre-multiplier total
     */
    public void recordHoney(SimulatorPlayer player, double honey) {
        creditResource(player, HONEY_RESOURCE, honey);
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
     * {@link #HONEY_RESOURCE} disagree, which is a fact a human has to fix.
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
