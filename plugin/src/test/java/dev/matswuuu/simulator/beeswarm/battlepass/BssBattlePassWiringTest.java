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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The battle pass season, and the absence of the progression this repository used to supply.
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
 * <h2>What was deleted, and why this file is smaller than it was</h2>
 *
 * <p>{@code BssBattlePassProgression} (the tier roll) and
 * {@code BssBattlePassShopProgressListener} (the write that triggered it) are gone, along with the
 * single {@code registerBeans()} statement that registered the listener. The arithmetic on the count:
 * six tests removed because they existed only to exercise those two classes, one more
 * ({@code theCompositionRootRegistersTheProgressionAsAnUnconditionalStatement}) inverted from
 * asserting the registration's presence to asserting its absence, one re-scoped
 * ({@code noChannelIsAddedAndNoFrozenFileIsEdited}, which had looped over the two deleted files),
 * and three added — two absence proofs and one characterisation.
 *
 * <p><b>The reason those six could not be kept is the point.</b> They were the only evidence that a
 * completed quest moved a tier, and that evidence described code this repository had added because
 * the platform has none: {@code PlayerBattlePassStore.setXp} has exactly one caller in the whole
 * platform jar — {@code PlayerBattlePassStoreDocument}, which reads a stored value — and
 * {@code BattlePassService} has no xp-award method at all. So the tests were real but they were
 * testing a local addition, and keeping them would have re-asserted the deletion's own absence.
 * {@link #aPurchaseDoesNotAdvanceTheTierOnThePlatformsOwnWiring()} is their replacement: it runs the
 * same fire the shop runs and asserts the store does <em>not</em> move.
 *
 * <p>What survives unchanged is everything about the platform and the shipped season, including the
 * two findings that were the reason the previous revision of {@code configs/battlePass.yml} was
 * rewritten: the {@code questsCache} boot blocker, and the fact that a {@code resource} criterion
 * reads a balance and reopens.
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

    // -------------------------------------------------- the counting question, answered

    /**
     * A purchase does <b>not</b> advance the tier, and that is now this repository's shape rather
     * than a gap in it.
     *
     * <p>This is the replacement for the six tests removed with
     * {@code BssBattlePassShopProgressListener} and {@code BssBattlePassProgression}, and it runs
     * the identical fire: {@code requirementService.callListeners(new GuideRequirementContext(player),
     * BuyShopProductRequirement.class, context)}, which is the shape {@code ShopService.buy} uses.
     * The only difference is that no listener of this repository's is registered to receive it —
     * which is the deletion.
     *
     * <p>So this is a characterisation, not a proof of absence: it would still pass if the deleted
     * listener were re-registered in {@code registerBeans()}, because no unit test can invoke that
     * method. {@link #theCompositionRootRegistersNoBattlePassProgression()} and
     * {@link #theBattlePassProgressionSourcesAreGone()} are the absence proofs; this is what the
     * absence <em>means</em> at runtime, and it is worth stating because the two together are the
     * whole of the change.
     *
     * <p>What a player has, after the deletion: the platform's menu, its {@code /battlepass}
     * command, its purchase and gift listeners, its reward claim, and
     * {@code BattlePassPurchaseEventListener}'s {@code setLevel} — a tier still moves when money is
     * spent. What they do not have is a code path from a completed quest to a tier, because the
     * platform has none: {@code PlayerBattlePassStore.setXp} has one caller in the whole jar and it
     * is the persistence document, and {@code BattlePassService} has no xp-award method. Every
     * quest in {@code configs/battlePass.yml} therefore reads 0 of its requirement through
     * {@code BattlePassMenu.getQuest}, and the three quest categories are decoration.
     *
     * <p>The counter is asserted as a {@code double}, for the reason
     * {@link #anAccumulatedProgressTruncatesWhenReadAsAnInt()} gives: a hundred additions of one
     * land on {@code 98.99999999999983}.
     */
    @Test
    void aPurchaseDoesNotAdvanceTheTierOnThePlatformsOwnWiring() {
        BattlePassQuest quest = questNamed("seasonal", "bp-seasonal-canister");
        int required = requiredOf(quest);
        BeeSwarmPlayer player = newPlayer();
        PlayerBattlePassStore store = player.getBattlePassStore();

        // The platform's own read side, so the assertion is not merely "our listener is not
        // registered": it is that the number the menu would draw does not move either.
        RequirementService service = shopRequirementService();

        for (int i = 0; i < 3 * required; i++) {
            fireBuy(player, "noob-shop", "canister");
        }

        assertEquals(0.0, store.getProgress("seasonal", "bp-seasonal-canister").toDouble(), 1e-9,
                "three thresholds' worth of purchases and PlayerBattlePassStore.questProgress is "
                        + "still empty. addProgress has no caller in this build: the platform's own "
                        + "BattlePassRequirementDelegateListener is registered on six "
                        + "AbstractRequirementListeners, and every RequirementService.callListeners "
                        + "site in simulator-core passes a GuideRequirementContext, which its "
                        + "Delegate<BattlePassRequirementContext> does not match. The listener that "
                        + "closed that gap is deleted.");
        assertEquals(0, store.getXp(), "so nothing banked");
        assertEquals(1, store.getLevel(),
                "and the tier is where PlayerBattlePassStore's constructor seeded it. This is the "
                        + "behaviour a player has now: a tier moves on a premium PURCHASE, which is "
                        + "BattlePassPurchaseEventListener, and on nothing else.");
        assertFalse(service.isRequirementCompleted(
                        new BattlePassRequirementContext(player, categoryOf("seasonal"), quest),
                        quest.getRequirement()),
                "and the menu draws this quest as incomplete forever. Its threshold is "
                        + required + " units against a counter that is structurally always 0.");
    }

    /**
     * {@code ShopService.buy}'s own pay-site fire, verbatim.
     *
     * <p>{@code ShopService.buy} is the platform's, so what is reproduced here is exactly the part
     * of it the battle pass depended on: {@code requirementService.callListeners(new
     * GuideRequirementContext(player), BuyShopProductRequirement.class, new Context(Map.of(
     * SHOP_NAME, ..., PRODUCT_ID, ..., QUANTITY, ...)))}. The quantity is the product's own, which
     * is 1 for every shipped product — {@code ShopProductDefinition.quantity} defaults to
     * {@code BigNumber(1)} and {@code BssShopHandler} documents that no shipped product has any
     * other.
     */
    private static void fireBuy(BeeSwarmPlayer player, String shop, String product) {
        shopRequirementService().callListeners(new GuideRequirementContext(player),
                BuyShopProductRequirement.class,
                new RequirementListener.Context(Map.of(
                        BuyShopProductRequirement.SHOP_NAME, shop,
                        BuyShopProductRequirement.PRODUCT_ID, product,
                        BuyShopProductRequirement.QUANTITY, new BigNumber(1))));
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
     * The composition root's registration <b>is gone</b>, and this is the absence proof.
     *
     * <p>This assertion used to run the other way. It existed because a mutation run wrapped the
     * registration in {@code if (false)} and every test in this class still passed — the battle pass
     * was completely inert with a green build and a booted plugin. That is why it was written against
     * the exact statement text rather than against a mention.
     *
     * <p>The same fragility now points the other way, and that is deliberate. Read with comments
     * stripped, {@code registerBeans()} must not name {@code BssBattlePassProgression} or
     * {@code BssBattlePassShopProgressListener} at all: not as a statement, not inside an
     * {@code if}, not in a dead branch. A mention is enough to fail here, which is the opposite of
     * what the positive version needed and exactly what this one needs — the code is meant to be
     * unreachable, so any appearance of it in the composition root is the regression.
     *
     * <p>{@code requirementService.registerListener(} is checked too, because a re-registration
     * could name a different listener and still restore a second writer to the same
     * {@code questProgress} row. It is the one call this module makes nowhere else.
     */
    @Test
    void theCompositionRootRegistersNoBattlePassProgression() {
        String registerBeans = codeOf("BeeSwarmSimulatorModule.java");

        for (String forbidden : List.of(
                "BssBattlePassProgression", "BssBattlePassShopProgressListener",
                "requirementService.registerListener(")) {
            assertFalse(registerBeans.contains(forbidden),
                    "BeeSwarmSimulatorModule.registerBeans() mentions " + forbidden + ". The custom "
                            + "battle pass progression and its shop-progress listener were deleted, "
                            + "and nothing in this module may reintroduce a writer to "
                            + "PlayerBattlePassStore.questProgress or a roll of the tier: the "
                            + "platform ships neither - PlayerBattlePassStore.setXp has one caller "
                            + "in the whole jar and it is the persistence document. What a player "
                            + "loses by this is tier advancement from quest progress, and that is "
                            + "deliberate. If it is being restored, it is a feature decision and "
                            + "this assertion is what must be deleted with it - not worked around.\n"
                            + registerBeans);
        }
    }

    /**
     * The two deleted source files are gone, under either module's source root.
     *
     * <p>The other half of the absence, and the half a code-reading assertion cannot give: this
     * fails on the <em>files</em>, so restoring either one — even commented out, even unreferenced,
     * even in a state that would not compile — fails the build. Without it, a re-added class that
     * nothing registers would sit in the tree passing
     * {@link #theCompositionRootRegistersNoBattlePassProgression()}, which is the exact
     * half-restored state this project keeps meeting.
     */
    @Test
    void theBattlePassProgressionSourcesAreGone() {
        for (String fileName : List.of("BssBattlePassProgression.java",
                "BssBattlePassShopProgressListener.java")) {
            Path found = null;
            for (String root : List.of(
                    "plugin/src/main/java/dev/matswuuu/simulator/beeswarm/battlepass/",
                    "src/main/java/dev/matswuuu/simulator/beeswarm/battlepass/")) {
                Path candidate = Path.of(root, fileName);
                if (Files.exists(candidate)) {
                    found = candidate;
                    break;
                }
            }
            assertNull(found, fileName + " is back. It was deleted because the platform provides no "
                    + "xp-award path for it to delegate to — PlayerBattlePassStore.setXp has exactly "
                    + "one caller in dev.matswuuu.simulator:plugin (PlayerBattlePassStoreDocument, "
                    + "which reads a stored value) and BattlePassService has no award method at "
                    + "all. A restored copy must come with the platform fix that makes it "
                    + "unnecessary, and this assertion is what has to be deleted alongside it.");
        }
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
                            + "battle pass is the platform's alone now - the custom progression that "
                            + "used to be this module's one statement was deleted, so this list is "
                            + "the whole of what the module must never add back:\n"
                            + registerBeans);
        }
    }

    /**
     * No new channel, and no frozen file touched.
     *
     * <p><b>Re-scoped by the deletion, and this is the one test in the class whose scope
     * legitimately changed.</b> It used to loop over the two deleted sources to assert they declared
     * no {@code BssChannel} and no {@code org.bukkit.entity.Player}, which was a claim about code
     * this repository had written. That claim is now vacuous — the files it read no longer exist,
     * and {@link #theBattlePassProgressionSourcesAreGone()} asserts that instead.
     *
     * <p>What is left is the half that was never about the deleted code and still holds: the two
     * frozen files this feature could have reached through and did not. {@code BssChannel} is a
     * frozen enum, and the shop handler and the honey bridge are in frozen packages. The deletion
     * makes them further from being touched, not closer.
     */
    @Test
    void noChannelIsAddedAndNoFrozenFileIsEdited() {
        String registerBeans = codeOf("BeeSwarmSimulatorModule.java");
        assertFalse(registerBeans.contains("BssChannel"),
                "a battle pass that needed a payload of its own would have been tempted to add an "
                        + "entry to BssChannel, which is frozen. Nothing did: the design reused "
                        + "ShopService's existing BuyShopProductRequirement fire, and the custom "
                        + "half of it has now been deleted outright.");

        String shopHandler = codeOf("shop/BssShopHandler.java");
        assertFalse(shopHandler.contains("BattlePass"),
                "BssShopHandler is in the frozen shop package and must not have been edited for the "
                        + "battle pass. The write was a RequirementService listener instead, so a "
                        + "purchase reached it without the shop handler knowing - and now nothing in "
                        + "this module writes to questProgress at all.");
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
     * <p>Two things follow, and neither is worked around here:
     *
     * <ul>
     *   <li>{@code BattlePassMenu.getQuest} <b>is</b> affected: it is
     *       {@code completed.toInt()} for the menu's {@code currentProgress}, so a player who has
     *       bought 99 of something is shown 98. Cosmetic, and the platform's to fix. (As of the
     *       deletion of the custom progression nothing in this module writes that counter, so the
     *       menu draws 0 regardless — the defect stands for the day the platform grows a
     *       writer.)</li>
     *   <li>This is why {@link #aPurchaseDoesNotAdvanceTheTierOnThePlatformsOwnWiring()} compares
     *       {@code toDouble()} with a tolerance. Asserting {@code toInt() == 99} would have been
     *       asserting the platform's truncation, and asserting 98 would have been asserting its
     *       drift - neither is a property of this repository's code.
     *       {@code dev.matswuuu.simulator:commons} is frozen, so the finding is recorded rather
     *       than repaired.</li>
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
                        + "repaired - and it is why the counter assertion compares toDouble().");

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
                        + "unbounded one - which is why the historical tier assertions had to buy "
                        + "until the store moved rather than buy a fixed number of times.");
    }

    // ------------------------------------------------------------------ helpers

    private static BeeSwarmPlayer newPlayer() {
        return new BeeSwarmPlayer(PLAYER_ID);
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
