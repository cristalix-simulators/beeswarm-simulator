package dev.matswuuu.simulator.beeswarm.battlepass;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.battlepass.BattlePassRequirementContext;
import dev.matswuuu.simulator.battlepass.PlayerBattlePassStore;
import dev.matswuuu.simulator.battlepass.config.BattlePassConfig;
import dev.matswuuu.simulator.battlepass.config.BattlePassLevel;
import dev.matswuuu.simulator.battlepass.config.BattlePassQuest;
import dev.matswuuu.simulator.battlepass.config.BattlePassQuestCategory;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.guide.GuideRequirementContext;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.BuyShopProductRequirement;
import dev.matswuuu.simulator.requirement.config.Requirement;
// simulator-core moved RebirthRequirement from dev.matswuuu.simulator.requirement.config into
// a per-family subpackage (dev.matswuuu.simulator.requirement.config.rebirth) between
// 1.0.0-SNAPSHOT builds 975 and 978. The class is the same one and the assertion is unchanged -
// only the package it lives in moved, so this is an import update rather than a change to what
// is being claimed.
import dev.matswuuu.simulator.requirement.config.rebirth.RebirthRequirement;
import dev.matswuuu.simulator.requirement.config.ResourceRequirement;
import dev.matswuuu.simulator.requirement.handler.BuyShopProductRequirementHandler;
import dev.matswuuu.simulator.requirement.handler.ResourceRequirementHandler;
import dev.matswuuu.simulator.requirement.listener.RequirementListener;
import dev.matswuuu.simulator.reward.config.GameObjectReward;
import dev.matswuuu.simulator.reward.config.Reward;
import dev.matswuuu.simulator.reward.config.StatReward;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The battle pass season, and the two halves of it the platform does not supply.
 *
 * <h2>What the platform owns, established rather than assumed</h2>
 *
 * <p>Verified against the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar
 * (build 972, sha1-prefix {@code 4b1e0d1e}), by {@code javap} over the extracted classes and not
 * against simulator-core's source tree:
 *
 * <ul>
 *   <li>{@code ConfigModule.registerConfigs} binds {@code BattlePassConfig} at
 *       {@code simulator.battlePass}, so {@code BeeSwarmConfigModule} inherits the prefix and
 *       {@link BssTestConfigs#battlePassConfig()} is a recipe for a prefix this project does not
 *       register.</li>
 *   <li>{@code SimulatorModule.preInit} builds {@code BattlePassService}, {@code BattlePassMenu},
 *       {@code BattlePassCommand}, registers the gift, purchase, reward and skip-level listeners,
 *       constructs {@code BattlePassRequirementDelegateListener} and schedules the 1200-tick
 *       reset.</li>
 *   <li>{@code PlayerBattlePassStore.questProgress} is a {@code Table<String, String, BigNumber>}
 *       written only by {@code addProgress} (an add) and cleared only by
 *       {@code BattlePassService.resetPlayerQuests} on a period boundary.</li>
 * </ul>
 *
 * <h2>What is missing, and it is three things rather than config</h2>
 *
 * <ol>
 *   <li><b>The {@code questsCache} boot blocker is fixed, and this is the check that would have
 *       caught it.</b> {@link #thePlatformsQuestsCacheIsInitialisedSoACategoryCannotNpe()} builds
 *       the platform's {@code BattlePassConfig} through its own no-arg constructor, feeds it a
 *       category and reads the quest back. Before simulator-core's fix that threw
 *       {@link NullPointerException}; the shipped file binds either way, so the shipped file is
 *       NOT what would have caught it.</li>
 *   <li><b>A {@code resource} criterion cannot be used in a battle pass quest at all.</b>
 *       {@link #aResourceBackedQuestCannotBeReadAtAll()} executes the failure. The previous
 *       revision of {@code configs/battlePass.yml} shipped exactly that, so the battle pass menu
 *       threw on open.</li>
 *   <li><b>Nothing on the platform turns a completed quest into a tier.</b>
 *       {@code PlayerBattlePassStore.setXp} has no caller outside its persistence document and
 *       {@code setLevel} is only reached by a premium purchase, so
 *       {@link #aTierAdvancesWhenItsCounterAdvances()} is a claim about this repository's two
 *       classes and about nothing else.</li>
 * </ol>
 */
class BssBattlePassWiringTest {

    private static final UUID PLAYER_ID = new UUID(26, 10);

    private static final double EPSILON = 1e-9;

    /**
     * Bound once.
     *
     * <p>{@link dev.matswuuu.simulator.beeswarm.item.BssTestConfigs#battlePassConfig()} builds a
     * whole {@code ConfigurationService} and calls {@code reload()} on it, so a test that called it
     * per purchase would re-parse every config file in the tree a few hundred times. The supplier is
     * also handed to the listener and the progression as the same instance, which is what a
     * {@code ConfigSupplier} is for.
     */
    private static ConfigSupplier<BattlePassConfig> supplier;

    private static BattlePassConfig bound;

    @BeforeAll
    static void bindTheSeason() {
        supplier = BssTestConfigs.battlePassConfig();
        bound = supplier.get();
        assertNotNull(bound, "simulator.battlePass did not bind");
    }

    // -------------------------------------------- the blocker this slice inherited

    /**
     * The boot blocker slice 5 found and slice 6 confirmed fixed, re-verified against the artifact
     * this slice resolves.
     *
     * <p>{@code BattlePassConfig} declares {@code private Map<String, BattlePassQuest> questsCache}.
     * In the jar slice 5 read it was non-final with no initialiser, so {@code setQuestCategories}
     * wrote into {@code null} for the first quest of the first category and
     * {@code getQuestById} dereferenced it. Any non-empty {@code questCategories} therefore NPEd at
     * boot, for every simulator.
     *
     * <p>In build 972 the field is {@code private final} and the constructor's bytecode is
     * {@code new HashMap; putfield questsCache} before {@code return} - verified with
     * {@code javap -p -c} on the extracted class, not by reading the source tree. This test is the
     * executable form of that reading, and it is deliberately <b>not</b> a check on the shipped
     * YAML: a file with an empty {@code questCategories} list would bind perfectly well against the
     * broken class and this defect with it.
     */
    @Test
    void thePlatformsQuestsCacheIsInitialisedSoACategoryCannotNpe() {
        BattlePassConfig config = new BattlePassConfig();
        BattlePassQuest quest = new BattlePassQuest();
        quest.setXpReward(42);
        ResourceRequirement requirement = new ResourceRequirement();
        requirement.setId("probe-requirement");
        quest.setRequirement(requirement);
        BattlePassQuestCategory category = new BattlePassQuestCategory();
        category.setId("probe-category");
        category.setDisplayName("probe");
        category.setQuests(List.of(quest));

        assertDoesNotThrow(() -> config.setQuestCategories(List.of(category)),
                "setQuestCategories writes into questsCache; an uninitialised field is an NPE here");
        assertSame(quest, assertDoesNotThrow(() -> config.getQuest("probe-requirement"),
                        "getQuest reads questsCache unconditionally, so a null field is an NPE here"),
                "and the quest is retrievable by the id getQuest is called with");
    }

    // ------------------------------- the criterion shape the platform can actually read

    /**
     * THE COUNTING QUESTION, executed: a {@code resource} criterion reads the BALANCE and reopens.
     *
     * <p>This is the trap the brief predicted, and it is real. My first reading of the platform said
     * otherwise - that {@code ResourceRequirementHandler} was registered with no delegates and
     * therefore supported nothing - and that reading was wrong in a way worth recording, because it
     * came from {@code AbstractRequirementHandler.supports} rather than from
     * {@code BigNumberRequirementHandler}, which is the class {@code ResourceRequirementHandler}
     * actually extends and which <b>overrides</b> {@code supports} with
     * {@code GenericUtils.matchByGenericSuperClass(getClass(), context, requirement)} and asks for
     * no delegate at all. So it answers for a {@code BattlePassRequirementContext}, and its
     * {@code getCompleted} is {@code player.getResource(name).map(GameResource::getValue)}.
     *
     * <p>So the previous revision of {@code configs/battlePass.yml} - whose one quest was
     * {@code bp-daily-collect}, {@code type: resource}, {@code resourceName: honey},
     * {@code value: 1000} - was a completed daily quest that the first purchase at {@code noob-shop}
     * would have reopened, with its tier re-earnable. {@code BssShopHandler} is wired and the shop
     * takes honey, so that was a live defect and not a future one.
     *
     * <p>The {@code null} {@code GameObjectService} is honest and {@code getDescription} is the only
     * method that touches it, which this test never calls.
     */
    @Test
    void aResourceBackedCriterionReadsTheBalanceAndReopensOnASpend() {
        RequirementService service = new RequirementService();
        // Exactly what SimulatorModule registers.
        service.registerHandler(new ResourceRequirementHandler(null));
        ResourceRequirement requirement = new ResourceRequirement();
        requirement.setId("bp-daily-collect");
        requirement.setResourceName(BeeSwarmPlayer.HONEY_RESOURCE);
        requirement.setValue(new BigNumber(1000));
        BeeSwarmPlayer player = BssTestConfigs.withBalance(newPlayer(), 1500);
        BattlePassQuest quest = quest("bp-daily-collect", requirement, 150);
        BattlePassRequirementContext context = new BattlePassRequirementContext(
                player, category("daily", Duration.ofHours(24), List.of(quest)), quest);

        assertEquals(1500, service.getCompleted(context, requirement).toInt(),
                "the criterion reads the honey IN THE PLAYER'S POCKET, not a counter");
        assertTrue(service.isRequirementCompleted(context, requirement),
                "1000 required and 1500 held, so the monolith's bp-daily-collect was complete");

        // The shop's own spend. `SimulatorPlayerService.takeItems` sets the value on the
        // GameResource rather than going through `addResource(String, BigNumber)`.
        player.getResource(BeeSwarmPlayer.HONEY_RESOURCE).orElseThrow()
                .setValue(new BigNumber(0));
        assertEquals(0.0, player.getResource(BeeSwarmPlayer.HONEY_RESOURCE)
                .orElseThrow().getValue().toDouble(), EPSILON, "the balance is spent");

        assertFalse(service.isRequirementCompleted(context, requirement),
                "and the completed criterion is INCOMPLETE again. Nothing is wrong with the player, "
                        + "the shop, or the tier roll - a criterion that reads a balance cannot "
                        + "survive a shop, which is why configs/battlePass.yml names no `resource` "
                        + "criterion and the shipped ones are all buy-shop-product counters");
    }

    /**
     * The same construction, for the one criterion type the platform carries on both halves, so
     * the assertion above is about {@code resource} and not about a broken test harness.
     */
    @Test
    void aBuyShopProductCriterionIsReadableBecauseThePlatformGivesItADelegate() {
        RequirementService service = shopRequirementService();
        BuyShopProductRequirement requirement = new BuyShopProductRequirement();
        requirement.setId("probe");
        requirement.setShopName("noob-shop");
        requirement.setProductId("noob-scooper");
        requirement.setQuantity(new BigNumber(3));
        BattlePassQuest quest = quest("probe", requirement, 10);
        BattlePassRequirementContext context = new BattlePassRequirementContext(
                newPlayer(), category("hourly", Duration.ofHours(1), List.of(quest)), quest);

        assertEquals(3, service.getRequired(context, requirement).toInt(),
                "BuyShopProductRequirementHandler.getRequired is the requirement's own quantity, "
                        + "and it resolves only because SimulatorModule gives that handler a "
                        + "BattlePassRequirementContext.HANDLER delegate - the difference from the "
                        + "resource case above, and the reason the shipped criteria are this type");
    }

    /**
     * No shipped criterion is one that reads a balance.
     *
     * <p>The counterpart of {@link #aResourceBackedCriterionReadsTheBalanceAndReopensOnASpend()},
     * and the assertion that keeps this file from shipping the defect again. A {@code resource}
     * criterion and a {@code rebirth} criterion are the two state-derived subtypes -
     * {@code BigNumberRequirementHandler} and its subclass both override {@code supports} to skip
     * the delegate check - so both answer for a battle pass context by reading the player's
     * current value rather than an accumulating counter, and both reopen.
     *
     * <p>Named as a rule rather than a count, so adding a category or retyping a requirement is
     * what fails. The quest slice's {@code quest.yml} uses {@code resource} deliberately, and that
     * is correct there: a quest node that asks "have 1000 honey" is a legitimate line of a tree.
     * A battle pass tier is cumulative by construction, so the same requirement type is the wrong
     * one for it.
     */
    @Test
    void noShippedCriterionIsARequirementTypeThatReadsABalance() {
        Set<Class<?>> balanceReading = Set.of(ResourceRequirement.class, RebirthRequirement.class);
        List<String> offenders = new ArrayList<>();
        for (BattlePassQuestCategory category : config().getQuestCategories()) {
            for (BattlePassQuest quest : category.getQuests()) {
                if (balanceReading.contains(quest.getRequirement().getClass())) {
                    offenders.add(category.getId() + "/" + quest.getRequirement().getId()
                            + " is a " + quest.getRequirement().getClass().getSimpleName());
                }
                assertNotNull(quest.getRequirement().getId());
            }
        }
        assertTrue(offenders.isEmpty(),
                "a criterion that reads a balance. A battle pass tier is cumulative: a criterion that "
                        + "reads the player's current value reopens the moment they spend it, which "
                        + "is the defect the previous revision of this file shipped:\n"
                        + String.join("\n", offenders));
    }

    // ------------------------------------------------------ the counting question

    /**
     * The positive half: a tier advances when its underlying counter advances, and the advancement
     * is the platform's own store plus {@link BssBattlePassProgression}.
     *
     * <p>The whole path runs, not a simulation of it: the delegate's {@code addProgress} writes the
     * row the platform reads, the threshold is read through {@code RequirementService.getRequired},
     * and the tier is moved by the roll. The seasonal criterion is the one used here because
     * {@code xpReward: 2500} against a {@code requiredXp: 1000} ladder leaves two whole rungs in one
     * crossing, so the tier movement is unmistakable.
     *
     * <p>Nothing below is a magic number: the threshold, the xp and the rungs are all read from the
     * bound {@code simulator.battlePass}.
     *
     * <p>And on the platform as shipped the last three assertions are unreachable:
     * {@code PlayerBattlePassStore.setXp} has no caller outside its persistence document and
     * {@code setLevel} moves only on a premium PURCHASE, so nothing would have credited the xp this
     * quest pays.
     */
    @Test
    void aTierAdvancesWhenItsCounterAdvances() {
        BattlePassQuest quest = questNamed("seasonal", "bp-seasonal-canister");
        int required = requiredOf(quest);
        BeeSwarmPlayer player = newPlayer();
        PlayerBattlePassStore store = player.getBattlePassStore();
        assertEquals(1, store.getLevel(), "PlayerBattlePassStore's constructor seeds tier 1");
        assertEquals(0, store.getXp());

        // One purchase short of the threshold: the counter is real and nothing has moved.
        for (int i = 0; i < required - 1; i++) {
            buyOnce(player, "noob-shop", "canister");
        }
        assertEquals(required - 1.0,
                store.getProgress("seasonal", "bp-seasonal-canister").toDouble(), 1e-6,
                "the platform's own row, which is what BattlePassRequirementContext.HANDLER reads. "
                        + "Compared as a double: see anAccumulatedProgressTruncatesWhenReadAsAnInt "
                        + "for why toInt() would be asserting the platform's truncation instead.");
        assertEquals(1, store.getLevel(), "still tier 1 below the threshold");
        assertEquals(0, store.getXp(), "and nothing banked, because the award is on the crossing");

        int spent = crossTheThreshold(player, "noob-shop", "canister", 2 * required);
        assertTrue(spent > 0,
                "the threshold is reachable at all. " + required + " purchases were budgeted for a "
                        + required + "-unit threshold and " + spent + " did not do it.");
        assertEquals(1 + quest.getXpReward() / rungXp(), store.getLevel(),
                quest.getXpReward() + " xp against a " + rungXp() + " xp ladder, so that many whole "
                        + "rungs are consumed in one crossing");
        assertEquals(quest.getXpReward() % rungXp(), store.getXp(),
                "and the remainder is banked in the bar rather than discarded - xp is progress "
                        + "WITHIN a tier, which is what BattlePassMenu renders as experience/"
                        + "maxExperience");
    }

    /**
     * The negative half, and the specific trap this slice inherits.
     *
     * <p>A {@code resource} criterion reads a <em>balance</em>, so a "make ten honey" quest reopens
     * when the player spends honey - which is what
     * {@link #aResourceBackedCriterionReadsTheBalanceAndReopensOnASpend()} executes. The battle pass
     * prediction was that the same would happen here. It does not, and the reason is which handler
     * answers: {@code BuyShopProductRequirementHandler} extends {@code AbstractRequirementHandler}
     * and {@code SimulatorModule} registers it <em>with</em> a
     * {@code BattlePassRequirementContext.HANDLER} delegate, so the read resolves to
     * {@code store.getProgress(categoryId, requirementId)} - a table only {@code addProgress}
     * writes and only a period boundary clears. Nothing on that path reads a {@code GameResource}.
     *
     * <p>So this completes a quest, spends the player's entire honey balance, and asserts the
     * counter, the tier and the platform's own completion read are all untouched. Without it, a
     * future change that retyped the criterion to {@code resource} would look correct in a config
     * review and reopen a completed tier on the next purchase.
     */
    @Test
    void aTierDoesNotReopenWhenABalanceIsSpent() {
        BattlePassQuest quest = questNamed("seasonal", "bp-seasonal-canister");
        BeeSwarmPlayer player = BssTestConfigs.withBalance(newPlayer(), 5000);
        assertEquals(5000.0, player.getResource(BeeSwarmPlayer.HONEY_RESOURCE)
                .orElseThrow().getValue().toDouble(), EPSILON, "the balance the shop spends");

        assertTrue(crossTheThreshold(player, "noob-shop", "canister", 2 * requiredOf(quest)) > 0,
                "the quest is complete, which is the precondition of the whole test");
        PlayerBattlePassStore store = player.getBattlePassStore();
        int level = store.getLevel();
        int xp = store.getXp();
        double progress = store.getProgress("seasonal", "bp-seasonal-canister").toDouble();
        assertTrue(level > 1, "and it left the first tier, which is what makes the reopen visible");

        // The shop's own spend. SimulatorPlayerService.takeItems sets the value on the GameResource
        // rather than going through addResource(String, BigNumber) - which is what
        // BssTestConfigs.withBalance itself does when a player already holds one.
        player.getResource(BeeSwarmPlayer.HONEY_RESOURCE).orElseThrow()
                .setValue(new BigNumber(0));
        assertEquals(0.0, player.getResource(BeeSwarmPlayer.HONEY_RESOURCE)
                .orElseThrow().getValue().toDouble(), EPSILON, "the balance is gone");

        assertEquals(progress,
                store.getProgress("seasonal", "bp-seasonal-canister").toDouble(), 1e-9,
                "the counter is untouched by a spend: it is a running total, not a balance");
        assertEquals(level, store.getLevel(), "and so is the tier - a spent balance cannot reopen it");
        assertEquals(xp, store.getXp(), "including whatever was banked in the bar");

        // And the criterion still reads complete through the platform's own service, which is the
        // question BattlePassMenu.getQuest asks every time the menu is opened.
        RequirementService service = shopRequirementService();
        BattlePassRequirementContext context = new BattlePassRequirementContext(player,
                categoryOf("seasonal"), quest);
        assertTrue(service.isRequirementCompleted(context, quest.getRequirement()),
                "the menu would still draw this quest as complete after the spend");
    }

    /**
     * The award is on the crossing: a repeatable quest pays again, and an already-completed one pays
     * nothing more.
     *
     * <p>Without the edge, xp would be a function of "the quest is complete" rather than of "the
     * quest just became complete", and a player could farm a tier by buying one product forever -
     * the same defect as the balance re-reading, approached from the other side. The purchases past
     * the crossing are the whole point of this test and the reason
     * {@link #aTierAdvancesWhenItsCounterAdvances()} alone is not enough: without them a roll that
     * awarded on every single purchase would look identical.
     */
    @Test
    void xpIsAwardedOnTheCrossingOnly() {
        BattlePassQuest quest = questNamed("seasonal", "bp-seasonal-canister");
        int required = requiredOf(quest);
        BeeSwarmPlayer player = newPlayer();
        PlayerBattlePassStore store = player.getBattlePassStore();
        assertTrue(crossTheThreshold(player, "noob-shop", "canister", 2 * required) > 0,
                "the quest is complete");
        int level = store.getLevel();
        int xp = store.getXp();

        // Five more thresholds' worth of purchases, which must buy nothing: the criterion is
        // complete and stays complete, so no edge is ever crossed again.
        for (int i = 0; i < 5 * required; i++) {
            buyOnce(player, "noob-shop", "canister");
        }
        assertEquals(level, store.getLevel(), "five thresholds' worth of further purchases and not "
                + "one tier more. A tier could be farmed to the top by buying a single product, "
                + "which is the mirror image of the balance defect and would pass a test that only "
                + "checked that the counter grew.");
        assertEquals(xp, store.getXp(), "and not one xp more");
        assertTrue(store.getProgress("seasonal", "bp-seasonal-canister").toDouble() > required,
                "while the counter itself kept every purchase - so the assertions above are about "
                        + "the xp award and not about the progress having stopped");
    }

    /**
     * Buys until the store first moves, and returns how many purchases that took.
     *
     * <p>A loop rather than a fixed count, and the reason is a platform defect this class has to
     * account for: {@code BigNumber.add} plus {@code normalize()} loses about 1.7e-14 per hundred
     * additions, so a counter asked for exactly N units reads {@code N - 1.7e-14} and
     * {@code compareTo} correctly says it has NOT reached N. The crossing therefore lands one
     * purchase late. See {@link #anAccumulatedProgressTruncatesWhenReadAsAnInt()}.
     *
     * <p>It returns a negative number if the store never moved within {@code budget}, which every
     * caller asserts on - so a roll that stopped working fails the test that asked for the movement
     * rather than hanging.
     */
    private static int crossTheThreshold(BeeSwarmPlayer player, String shop, String product,
                                         int budget) {
        PlayerBattlePassStore store = player.getBattlePassStore();
        int level = store.getLevel();
        int xp = store.getXp();
        for (int i = 1; i <= budget; i++) {
            buyOnce(player, shop, product);
            if (store.getLevel() != level || store.getXp() != xp) {
                return i;
            }
        }
        return -1;
    }

    /**
     * A purchase of a different product advances nothing.
     *
     * <p>{@code GuideShopRequirementListener.supports} is what narrows a fired requirement to the
     * configured ones, and this listener <b>inherits</b> that method rather than reimplementing it
     * - which is why this test can state the property. A subclass that overrode {@code supports}
     * with a looser predicate would pay out for every shop purchase, and that is exactly the
     * silent widening the inheritance is there to prevent.
     */
    @Test
    void aPurchaseOfAnotherProductAdvancesNothing() {
        BeeSwarmPlayer player = newPlayer();
        PlayerBattlePassStore store = player.getBattlePassStore();

        for (int i = 0; i < 200; i++) {
            buyOnce(player, "pro-shop", "super-scooper");
        }
        assertEquals(0, store.getXp(), "no shipped criterion names pro-shop/super-scooper");
        assertEquals(1, store.getLevel());
    }

    /**
     * A stored player whose document never held a level.
     *
     * <p>{@code PlayerBattlePassStore}'s constructor seeds {@code level = 1}, but
     * {@code PlayerBattlePassStoreDocument}'s {@code level} is a bare {@code int} with no
     * initialiser and {@code to(document)} calls {@code setLevel} with it - so a player with a
     * document and no stored level arrives at 0. {@code BattlePassService.getLevel} is
     * {@code getLevels().get(level - 1)}, which is {@code get(-1)}. Unclamped, that is an
     * {@link IndexOutOfBoundsException} from a scheduled task, which {@code SafeScheduler.guard}
     * logs and swallows once a tick forever.
     */
    @Test
    void aStoredPlayerWithNoLevelDoesNotThrow() {
        BeeSwarmPlayer player = newPlayer();
        player.getBattlePassStore().setLevel(0);

        assertDoesNotThrow(() -> progression().awardXp(player, 10),
                "level 0 is reachable from PlayerBattlePassStoreDocument and getLevel(0) is "
                        + "getLevels().get(-1)");
        assertEquals(1, player.getBattlePassStore().getLevel(),
                "clamped to the first level rather than left at 0");
    }

    // ------------------------------------------------------------ the shipped season

    /**
     * The ladder, its XP, and the reason there are three of them.
     *
     * <p>{@code requiredXp: 1000} on all three is the monolith's own
     * {@code requiredExperience: 1000}, which it applied to all fifty of its tiers. The count is
     * the thing this file is short of, and it is short of it for a stated reason: the monolith's
     * rewards are twelve item names from five families this tree has not ported, plus two
     * {@code p13n} client models - see {@code configs/battlePass.yml}'s header. One level is not
     * an option, because {@code xp} is progress <em>within</em> a level and a one-rung ladder can
     * never be left.
     */
    @Test
    void theLadderIsTheMonolithsXpAndIsLongEnoughToBeLeft() {
        List<BattlePassLevel> levels = config().getLevels();
        assertEquals(3, levels.size(), "three tiers: the floor at which a roll is observable");
        assertTrue(levels.size() > 1,
                "one level cannot be left - BattlePassMenu pairs xp with the current level's "
                        + "requiredXp, so xp is progress WITHIN a level and a one-rung ladder ends "
                        + "at tier 1 forever");
        for (BattlePassLevel level : levels) {
            assertEquals(1000, level.getRequiredXp(),
                    "the monolith's requiredExperience, applied to every tier there too");
        }
        assertEquals(3, config().getBundleLevels(),
                "bundleLevels is what a SPECIAL purchase adds (BattlePassPurchaseEventListener), so "
                        + "it must not exceed the ladder: the placeholder's 50 would have handed a "
                        + "buyer level 51 of a one-level pass");
    }

    /**
     * The three categories, with the monolith's three periods and nothing else.
     *
     * <p>{@code HOURLY}/{@code DAILY}/{@code SEASONAL} become {@code hourly}/{@code daily}/
     * {@code seasonal} with {@code updateInterval} of one hour, one day and one year. The 8760 is
     * the only reading of "seasonal" the platform can express: {@code BattlePassQuestCategory}'s
     * constructor defaults the interval to {@code Duration.ofSeconds(-1)}, which
     * {@code isTimeToUpdateQuests} treats as "never", so an unset seasonal category would bind and
     * never reset.
     */
    @Test
    void theThreeCategoriesAreTheMonolithsThreePeriods() {
        List<BattlePassQuestCategory> categories = config().getQuestCategories();
        assertEquals(3, categories.size());
        assertEquals(List.of("hourly", "daily", "seasonal"),
                categories.stream().map(BattlePassQuestCategory::getId).toList());
        assertEquals(List.of(Duration.ofHours(1), Duration.ofHours(24), Duration.ofHours(8760)),
                categories.stream().map(BattlePassQuestCategory::getUpdateInterval).toList(),
                "HOURLY, DAILY, and a year for SEASONAL - the only reading of 'season' the platform's "
                        + "Duration-based interval can express");
    }

    /**
     * Every shipped criterion names a shop and a product that {@code configs/shop.yml} declares.
     *
     * <p>Nothing validates this at boot and nothing validates it at claim either.
     * {@code BuyShopProductRequirementHandler.getDescription} is the only reader of the two ids and
     * it throws {@code IllegalStateException("No shop found for id: ...")} - so the battle pass
     * menu, which calls {@code requirementService.getDescription} for every quest of every category,
     * is where a typo lands. That is the same failure shape as the {@code resource} case above and
     * it is why the criterion's ids are asserted against the real file rather than trusted.
     */
    @Test
    void everyShippedCriterionNamesAShopAndAProductThatShopYmlDeclares() {
        Set<String> shops = shopIds();
        Set<String> products = shopProductIds();
        List<String> missing = new ArrayList<>();
        for (BattlePassQuestCategory category : config().getQuestCategories()) {
            for (BattlePassQuest quest : category.getQuests()) {
                BuyShopProductRequirement requirement =
                        assertInstanceOf(BuyShopProductRequirement.class, quest.getRequirement(),
                                "every shipped criterion is a buy-shop-product, and the two halves "
                                        + "of the platform that carry it are named in "
                                        + "configs/battlePass.yml's header");
                if (!shops.contains(requirement.getShopName())) {
                    missing.add(requirement.getId() + ": no shop '" + requirement.getShopName() + "'");
                }
                if (!products.contains(requirement.getShopName() + "/" + requirement.getProductId())) {
                    missing.add(requirement.getId() + ": shop '" + requirement.getShopName()
                            + "' has no product '" + requirement.getProductId() + "'");
                }
            }
        }
        assertTrue(missing.isEmpty(), "criterion ids that do not resolve against shop.yml:\n"
                + String.join("\n", missing));
    }

    /**
     * Two quests in one category cannot share a requirement id.
     *
     * <p>{@code questProgress} is keyed {@code (categoryId, requirementId)} and
     * {@code BattlePassRequirementContext.HANDLER.getCompleted} reads
     * {@code store.getProgress(category.getId(), requirement.getId())} - so a shared id is a shared
     * row: the second quest would report the first's progress and complete when the first did. The
     * shipped ids are distinct; nothing in the platform checks it.
     */
    @Test
    void questRequirementIdsAreUniqueWithinTheirCategory() {
        for (BattlePassQuestCategory category : config().getQuestCategories()) {
            Set<String> ids = new LinkedHashSet<>();
            for (BattlePassQuest quest : category.getQuests()) {
                assertTrue(ids.add(quest.getRequirement().getId()),
                        "category '" + category.getId() + "' has two quests with requirement id '"
                                + quest.getRequirement().getId() + "'. They would share one row in "
                                + "questProgress, which is keyed (categoryId, requirementId)");
            }
            assertFalse(ids.isEmpty(),
                    "category '" + category.getId() + "' binds no quest. quests is @NotEmpty, so "
                            + "this is about a quest whose requirement id is null or blank - which "
                            + "would key every quest in the category to the same row");
        }
    }

    // ------------------------------------------------------------- the stat rewards

    /**
     * The stat rewards, checked with the predicate the player is checked with.
     *
     * <p>{@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} already walks
     * {@code simulator.battlePass} - it was in {@code STAT_REFERENCING_PREFIXES} before this slice
     * - so the two {@code CRITICAL_CHANCE} stat rewards are type-checked there. This is the same
     * fact expressed as the runtime predicate, because the guard compares a config's declared type
     * against {@code simulator.stat}'s and this runs {@code Stat.canMerge} against a stat the
     * service actually created. {@code canMerge} compares {@code getClass()}, so a
     * {@code PercentStat} on a name {@code simulator.stat} declares {@code flat} binds, validates,
     * is skipped by {@code getStatValue}, and logs nothing.
     */
    @Test
    void everyStatRewardMergesIntoTheStatSimulatorStatDeclares() {
        List<Reward> stats = allRewards().stream()
                .filter(StatReward.class::isInstance).toList();
        assertEquals(2, stats.size(),
                "two stat rewards, and they are the reason simulator.battlePass must STAY in "
                        + "ConfigResourcesTest's STAT_REFERENCING_PREFIXES: a listed prefix that "
                        + "yields no stat reference FAILS that guard, so a battle pass whose every "
                        + "reward were a game object would have to be removed from the list");
        for (Reward reward : stats) {
            Stat granted = assertInstanceOf(StatReward.class, reward).getStat();
            Stat declared = BssTestConfigs.statService()
                    .requireStatDefinition(granted.getName()).createStat();
            assertTrue(declared.canMerge(granted),
                    reward.getId() + " grants a " + granted.getClass().getSimpleName() + " for "
                            + granted.getName() + ", which simulator.stat declares as a "
                            + declared.getClass().getSimpleName() + ". Stat.canMerge compares "
                            + "getClass(), so the bonus is skipped and the reward is worth nothing.");
        }
    }

    /**
     * Every game-object reward names something that exists.
     *
     * <p>A {@code game-object} reward naming an unregistered name binds, validates, and then throws
     * out of {@code GameObjectService.create} the first time a player claims that tier - after the
     * claim has been recorded. This is why the season carries the four {@code *-local-booster}
     * names and none of the monolith's twelve unported item names, and the assertion is the thing
     * that keeps a future edit from adding one.
     */
    @Test
    void everyGameObjectRewardNamesARegisteredGameObject() {
        List<Reward> objects = allRewards().stream()
                .filter(GameObjectReward.class::isInstance).toList();
        assertEquals(4, objects.size(), "the four game-object rewards: one per booster level, on "
                + "each of the two tiers. A game-object reward naming an unregistered name binds, "
                + "validates, and throws out of GameObjectService.create on claim - AFTER the claim "
                + "is recorded, which is why the season carries the four *-local-booster names and "
                + "none of the monolith's twelve unported item names.");
        Set<String> boosters = BssTestConfigs.boosterConfig().get().getBoosters().stream()
                .map(definition -> definition.getName())
                .collect(java.util.stream.Collectors.toSet());
        for (Reward reward : objects) {
            GameObjectReward object = assertInstanceOf(GameObjectReward.class, reward);
            assertTrue(boosters.contains(object.getName()),
                    reward.getId() + " grants '" + object.getName() + "', which no registered "
                            + "GameObject definition produces. GameObjectService.create throws "
                            + "IllegalStateException on claim, after the claim is recorded. The four "
                            + "LOCAL boosters are the only monolith battle-pass reward names that "
                            + "resolve in this tree.");
            assertTrue(object.getQuantity().toInt() > 0, reward.getId() + " grants nothing");
        }
    }

    // --------------------------------------------- what this repo does and does not own

    /**
     * The composition root's registration, as a <b>statement</b> rather than as a mention.
     *
     * <p>{@code BeeSwarmSimulatorModule.registerBeans()} needs a live {@code Plugin} and a
     * completed {@code preInit()}, so no unit test can run it; reading its source is the only thing
     * a test in this repository can say about it. That is the same arrangement
     * {@code BssItemWiringTest} and {@code BssBoosterWiringTest} use, and for the same reason.
     *
     * <p><b>And it is written as a statement, because a mention was not enough.</b> A mutation run
     * wrapped the registration in {@code if (false)} and every test in this class still passed — the
     * battle pass would have been completely inert, with a green build and a booted plugin. That is
     * the ninth recurrence of the shape this project keeps meeting, so the assertion here is the
     * line itself, anchored at the method's base indentation: {@code if (false) <this>},
     * {@code someFlag && <this>}, {@code (<this>)} and a commented-out {@code // <this>} all move
     * the text and all fail.
     */
    @Test
    void theCompositionRootRegistersTheProgressionAsAnUnconditionalStatement() {
        String registerBeans = codeOf("BeeSwarmSimulatorModule.java");
        String statement = "        requirementService.registerListener("
                + "new BssBattlePassShopProgressListener(";

        assertTrue(registerBeans.contains("\n" + statement),
                "the battle pass write and its tier roll must be registered as an UNCONDITIONAL "
                        + "statement at registerBeans()'s base indentation, exactly:\n\n" + statement
                        + "\n\nNot found. An `if (false)` in front of it, or a `&&`, or a comment, "
                        + "or one indentation level in, and the battle pass becomes completely "
                        + "inert with a green build - which is what a mutation run caught here.\n\n"
                        + registerBeans);
        assertTrue(registerBeans.contains("new BssBattlePassProgression(configModule"
                        + ".getBattlePassConfig())"),
                "and the progression is built there, from the platform's own supplier. "
                        + "requirementService and battlePassService are protected SimulatorModule "
                        + "fields assigned in preInit(), so both are readable in this method.");
    }

    /**
     * The registrations the composition root must <b>not</b> contain.
     *
     * <p>Everything the platform already does, checked over the code with the comments stripped -
     * three of these names are named in this slice's own comments while explaining why they are
     * absent, and a check that read the raw text would fail on its own documentation.
     */
    @Test
    void theCompositionRootRegistersNothingThePlatformAlreadyOwns() {
        String registerBeans = codeOf("BeeSwarmSimulatorModule.java");

        for (String forbidden : List.of(
                "BattlePassService(", "BattlePassMenu(", "BattlePassCommand(",
                "PlayerBattlePassStore", "BattlePassConfig.class",
                "BattlePassLevel", "BattlePassQuest", "BattlePassRequirementDelegateListener",
                "getQuestCategories(", "getLevels(")) {
            assertFalse(registerBeans.contains(forbidden),
                    "BeeSwarmSimulatorModule.registerBeans() now mentions " + forbidden + ". Every "
                            + "one of those belongs to SimulatorModule or ConfigModule, which run "
                            + "before this method; re-doing one here is at best a duplicate. The "
                            + "battle pass needs exactly one statement and this is what should be "
                            + "reconsidered if that ever stops being true - not deleted:\n"
                            + registerBeans);
        }
    }

    /**
     * No new channel, and no frozen file touched.
     *
     * <p>Two claims, both checkable and both about this slice rather than about the platform.
     * {@code BssChannel} is frozen and a battle pass that needed a payload of its own would have
     * tempted one; the design deliberately reuses {@code ShopService}'s existing
     * {@code BuyShopProductRequirement} fire, so there is nothing to add. And the pay site is
     * {@code BssShopHandler}, which is in the frozen {@code shop} package - so the listener is
     * registered against {@code RequirementService} instead and the shop handler is not modified.
     */
    @Test
    void noChannelIsAddedAndNoFrozenFileIsEdited() {
        String listener = codeOf("battlepass/BssBattlePassShopProgressListener.java");
        String progression = codeOf("battlepass/BssBattlePassProgression.java");

        for (String source : List.of(listener, progression)) {
            assertFalse(source.contains("BssChannel"),
                    "a battle pass listener that declared a channel would be adding to a frozen "
                            + "enum. The criterion reuses the platform's own BuyShopProductRequirement "
                            + "fire, so there is nothing to add.");
            assertFalse(source.contains("org.bukkit.entity.Player"),
                    "no Bukkit Player is touched: the write happens on the shop's main-thread "
                            + "purchase path and needs only the SimulatorPlayer the platform's own "
                            + "GuideRequirementContext already carries");
        }
        // The shop handler and the collection bridge are the two frozen files this slice's design
        // would have had to touch if the criterion had not reused an existing pay site. Asserted by
        // their content rather than by a diff, because a test cannot run git.
        String shopHandler = codeOf("shop/BssShopHandler.java");
        assertFalse(shopHandler.contains("BattlePass"),
                "BssShopHandler is in the frozen shop package and this slice must not edit it. The "
                        + "battle pass write is a RequirementService listener instead, so a purchase "
                        + "reaches it without the shop handler knowing.");
        String bridge = codeOf("quest/CollectionProgressBridge.java");
        assertFalse(bridge.contains("BattlePass"),
                "and the honey bridge, which is the other frozen file the collection funnel would "
                        + "have gone through. A honey criterion is not usable in a battle pass quest "
                        + "at all, so nothing had to be added there.");
    }

    /**
     * A counter read through {@code toInt()} is one short, and the menu shows it.
     *
     * <p>Ninety-nine purchases of one unit accumulate to {@code 98.99999999999983}, not 99.
     * {@code BigNumber.add} adds mantissas and then {@code normalize()} repeatedly divides by ten
     * and multiplies by ten to keep the mantissa in [1, 10) - and a double does not survive a
     * hundred round trips through that pair. {@code toInt()} is {@code (int) toDouble()}, which
     * <b>truncates</b> rather than rounds, so the drift of 1.7e-14 becomes a whole unit.
     *
     * <p>Three things follow, and none of them is worked around here:
     *
     * <ul>
     *   <li>Nothing in {@code BssBattlePassProgression} is affected. Its threshold test is
     *       {@code BigNumber.compareTo}, which compares by value, and its own arithmetic is on
     *       {@code int}.</li>
     *   <li>{@code BattlePassMenu.getQuest} <b>is</b> affected: it is
     *       {@code completed.toInt()} for the menu's {@code currentProgress}, so a player who has
     *       bought 99 of something is shown 98. Cosmetic, and the platform's to fix.</li>
     *   <li>This is why the assertions above compare {@code toDouble()} with a tolerance. Asserting
     *       {@code toInt() == 99} would have been asserting the platform's truncation, and asserting
     *       98 would have been asserting its drift - neither is a property of this repository's
     *       code. {@code dev.matswuuu.simulator:commons} is frozen, so the finding is recorded
     *       rather than repaired.</li>
     * </ul>
     */
    @Test
    void anAccumulatedProgressTruncatesWhenReadAsAnInt() {
        BigNumber counter = new BigNumber(1);
        for (int i = 1; i < 99; i++) {
            counter.add(new BigNumber(1));
        }
        assertEquals(99.0, counter.toDouble(), 1e-9, "the value is 99 to any sane tolerance");
        assertEquals(98, counter.toInt(),
                "and toInt() truncates it to 98. BigNumber.add plus normalize() loses ~1.7e-14 over "
                        + "ninety-eight additions, and (int) toDouble() turns that into a whole "
                        + "unit. BattlePassMenu.getQuest reads currentProgress through toInt(), so "
                        + "the menu is one short. commons is frozen, so this is recorded, not "
                        + "repaired - and it is why the tier assertions compare toDouble().");

        // The same drift, and this is the half that is not cosmetic. A threshold of exactly 99 is
        // NOT reached by 99 additions, because compareTo is right and the value is 98.99999999999983.
        // So a threshold comparison is correct and still fires one event late, and every assertion
        // in this class that wants a crossing therefore buys until the store moves rather than
        // buying a fixed number of times. The roll compares with BigNumber.compareTo - the
        // platform's own ordering - so it is the drift and not the comparison that is off.
        BigNumber threshold = new BigNumber(99);
        assertTrue(counter.compareTo(threshold) < 0,
                "98.99999999999983 < 99, and compareTo says so because it orders by value. A quest "
                        + "asking for 99 of something is therefore completed on the hundredth "
                        + "purchase, not the ninety-ninth.");
        BigNumber oneMore = counter.copy();
        oneMore.add(new BigNumber(1));
        assertTrue(oneMore.compareTo(threshold) >= 0,
                "and the hundredth crosses it, so the delay is exactly one event rather than an "
                        + "unbounded one - which is why crossTheThreshold budgets two thresholds");
    }

    /**
     * The progression reads the same numbers the platform's own accessor would.
     *
     * <p>{@code BattlePassService.getMaxLevel()} is {@code getLevels().size()} and
     * {@code getLevel(int)} is {@code getLevels().get(level - 1)} - one line each, verified in the
     * resolved jar's bytecode. {@code BssBattlePassProgression} computes both from the same list
     * rather than holding the service, because the service cannot be constructed or even subclassed
     * without {@code ru.cristalix.core}, which may not go on this test classpath. If the platform's
     * accessor ever stops being those two lines, this is the assertion that notices.
     */
    @Test
    void theProgressionReadsTheSameLadderThePlatformsAccessorWould() {
        BssBattlePassProgression progression = progression();
        List<BattlePassLevel> levels = config().getLevels();
        assertEquals(levels.size(), progression.maxLevel(),
                "BattlePassService.getMaxLevel() is getLevels().size() - verified in the resolved "
                        + "jar, not read from the source tree");
        assertTrue(levels.size() >= 2, "and there is a ladder to be on");
        // getLevel(level) is getLevels().get(level - 1), and that is the expression the roll's
        // loop uses; the roll tests above are what observe it, because a loop that indexed
        // `level` instead would throw IndexOutOfBounds on its first iteration.
        assertTrue(levels.get(0).getRequiredXp() > 0, "BattlePassLevel.requiredXp is @Positive");
    }

    // ------------------------------------------------------------------ helpers

    /**
     * The one purchase, end to end.
     *
     * <p>{@code ShopService.buy} is the pay site and it is the platform's, so what is reproduced
     * here is exactly the part of it the battle pass depends on:
     * {@code requirementService.callListeners(new GuideRequirementContext(player),
     * BuyShopProductRequirement.class, new Context(Map.of(SHOP_NAME, ..., PRODUCT_ID, ...,
     * QUANTITY, ...)))}. The quantity is the product's own, which is 1 for every shipped product -
     * {@code ShopProductDefinition.quantity} defaults to {@code BigNumber(1)} and
     * {@code BssShopHandler} documents that no shipped product has any other.
     */
    private static void buyOnce(BeeSwarmPlayer player, String shop, String product) {
        RequirementService service = shopRequirementService();
        service.registerListener(new BssBattlePassShopProgressListener(
                supplier, service, progression()));
        service.callListeners(new GuideRequirementContext(player), BuyShopProductRequirement.class,
                new RequirementListener.Context(Map.of(
                        BuyShopProductRequirement.SHOP_NAME, shop,
                        BuyShopProductRequirement.PRODUCT_ID, product,
                        BuyShopProductRequirement.QUANTITY, new BigNumber(1))));
    }

    private static BeeSwarmPlayer newPlayer() {
        return new BeeSwarmPlayer(PLAYER_ID);
    }

    private static BssBattlePassProgression progression() {
        return new BssBattlePassProgression(supplier);
    }

    /**
     * The two handlers the platform registers for a shop criterion, in the platform's own shape:
     * {@code BuyShopProductRequirementHandler} <b>with</b> a
     * {@code BattlePassRequirementContext.HANDLER} delegate, which is what makes the read resolve.
     *
     * <p>The {@code null} {@code ShopService} is honest and the class comment says why:
     * {@code getRequired} is {@code requirement.getQuantity()} and never touches it, and
     * {@code getDescription} - the only method that does - is what
     * {@link #everyShippedCriterionNamesAShopAndAProductThatShopYmlDeclares()} checks against
     * {@code shop.yml} directly, because building a {@code ShopService} needs the whole shop.
     */
    private static RequirementService shopRequirementService() {
        RequirementService service = new RequirementService();
        service.registerHandler(new BuyShopProductRequirementHandler(null) {{
            addDelegate(BattlePassRequirementContext.HANDLER);
        }});
        return service;
    }

    private static BattlePassConfig config() {
        return bound;
    }

    /**
     * Every shipped reward, both tiers of every level, {@code getAllRewards(true)} per level.
     *
     * <p>Both tiers rather than the free one only, because {@code BattlePassLevel.getRewards} and
     * {@code getPremiumRewards} are private and {@code getAllRewards(boolean)} is the only public
     * accessor - and a premium reward that named an unregistered object would be exactly as
     * unclaimable as a free one.
     */
    private static List<Reward> allRewards() {
        List<Reward> rewards = new ArrayList<>();
        for (BattlePassLevel level : config().getLevels()) {
            rewards.addAll(level.getAllRewards(true));
        }
        return rewards;
    }

    /**
     * A file's code with its comments removed.
     *
     * <p>Needed because the assertions below are about what a file <em>does</em>, and three of the
     * strings they look for - {@code PlayerBattlePassStore}, {@code BssChannel},
     * {@code BattlePassQuest} - are all named in this slice's own comments while explaining exactly
     * why they are absent. A check that read the raw text would fail on its own documentation, and
     * the obvious repair - deleting the explanation - is the wrong one.
     */
    private static String codeOf(String fileName) {
        String source = readSource(fileName);
        return source
                .replaceAll("(?s)/\\*.*?\\*/", " ")
                .replaceAll("(?m)//.*$", " ");
    }

    /**
     * Reads a file of this repository from source.
     *
     * <p>{@code BeeSwarmSimulatorModule.registerBeans()} needs a live {@code Plugin} and a completed
     * {@code preInit()}, so no unit test can run it, and reading its text is the only thing a test
     * here can say about it - the same arrangement {@code BssItemWiringTest} uses. Its helper knows
     * three package roots; this slice's files live in {@code battlepass/}, and the two frozen files
     * it asserts are untouched live in {@code shop/} and {@code quest/}, so the roots are resolved
     * from the module directory rather than by extending a shared list.
     */
    private static String readSource(String fileName) {
        for (String root : List.of("plugin/src/main/java/dev/matswuuu/simulator/beeswarm/",
                "src/main/java/dev/matswuuu/simulator/beeswarm/")) {
            Path path = Path.of(root, fileName);
            if (Files.isRegularFile(path)) {
                try {
                    return Files.readString(path);
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot read " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find " + fileName + " under "
                + Path.of("").toAbsolutePath()
                + " - this test reads production sources because nothing can invoke registerBeans() "
                + "without a live server. If a class was moved, fix the path here rather than "
                + "skipping the assertion.");
    }

    private static BattlePassQuest quest(String id, Requirement requirement, int xpReward) {
        BattlePassQuest quest = new BattlePassQuest();
        quest.setRequirement(requirement);
        quest.setXpReward(xpReward);
        assertNotNull(id);
        return quest;
    }

    private static BattlePassQuestCategory category(String id, Duration interval,
                                                    List<BattlePassQuest> quests) {
        BattlePassQuestCategory category = new BattlePassQuestCategory();
        category.setId(id);
        category.setDisplayName(id);
        category.setUpdateInterval(interval);
        category.setQuests(quests);
        return category;
    }

    /** The configured quest with this requirement id, failing loudly rather than returning null. */
    private static BattlePassQuest questNamed(String categoryId, String requirementId) {
        BattlePassQuestCategory category = categoryOf(categoryId);
        for (BattlePassQuest quest : category.getQuests()) {
            if (quest.getRequirement().getId().equals(requirementId)) {
                return quest;
            }
        }
        throw new AssertionError(categoryId + " has no quest with requirement id " + requirementId);
    }

    private static BattlePassQuestCategory categoryOf(String categoryId) {
        for (BattlePassQuestCategory category : config().getQuestCategories()) {
            if (category.getId().equals(categoryId)) {
                return category;
            }
        }
        throw new AssertionError("simulator.battlePass has no category " + categoryId);
    }

    /** The threshold a {@code buy-shop-product} criterion is measured against: its own quantity. */
    private static int requiredOf(BattlePassQuest quest) {
        return assertInstanceOf(BuyShopProductRequirement.class, quest.getRequirement())
                .getQuantity().toInt();
    }

    /**
     * The {@code requiredXp} of every rung.
     *
     * <p>The monolith applied one ladder value to all fifty of its tiers, so all three of ours are
     * the same number, and {@link #after(int)}'s division is only valid because they are.
     * {@link #theLadderIsTheMonolithsXpAndIsLongEnoughToBeLeft()} is what asserts that.
     */
    private static int rungXp() {
        return config().getLevels().get(0).getRequiredXp();
    }

    /** Every shop id in {@code configs/shop.yml}. */
    private static Set<String> shopIds() {
        return BssTestConfigs.shopConfig().get().getShops().stream()
                .map(shop -> shop.getId())
                .collect(java.util.stream.Collectors.toSet());
    }

    /** Every {@code shopId/productId} pair in {@code configs/shop.yml}, products of all categories. */
    private static Set<String> shopProductIds() {
        Set<String> pairs = new LinkedHashSet<>();
        for (var shop : BssTestConfigs.shopConfig().get().getShops()) {
            for (var category : shop.getCategories()) {
                for (var product : category.getProducts()) {
                    pairs.add(shop.getId() + "/" + product.getName());
                }
            }
        }
        return pairs;
    }

}
