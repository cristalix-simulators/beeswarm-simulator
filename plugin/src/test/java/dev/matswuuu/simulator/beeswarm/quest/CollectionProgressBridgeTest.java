package dev.matswuuu.simulator.beeswarm.quest;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.config.format.ConfigFormatRegistry;
import dev.matswuuu.config.provider.ClasspathConfigProvider;
import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.user.CollectedPollenData;
import dev.matswuuu.simulator.beeswarm.user.PollenCalculation;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.game.resource.GameResourceFactory;
import dev.matswuuu.simulator.game.resource.config.GameResourceConfig;
import dev.matswuuu.simulator.game.resource.config.GameResourceDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.quest.QuestData;
import dev.matswuuu.simulator.quest.QuestRequirementContext;
import dev.matswuuu.simulator.player.config.PlayerConfig;
import dev.matswuuu.simulator.quest.config.QuestConfig;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.config.ResourceRequirement;
import dev.matswuuu.simulator.requirement.handler.ResourceRequirementHandler;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The proof that a collection is wired to the platform's quest and leaderboard stores.
 *
 * <h2>Every service here is the real one</h2>
 *
 * <p>The real {@link PollenManager}, the real {@link PollenConversionService}, the real
 * {@link RequirementService} holding the platform's own {@link ResourceRequirementHandler}, the real
 * {@link GameObjectService} holding the platform's own {@link GameResourceFactory}, and a real
 * {@link BeeSwarmPlayer} with real stat registrations. The only double is the leaderboard write,
 * which cannot be doubled by mocking without putting {@code ru.cristalix.core:bukkit-api} on the
 * test classpath — and the write is not the interesting half. The interesting half is that a
 * resource went up and a requirement moved, and nothing in between is a stand-in.
 *
 * <h2>The requirement is read through a quest context, and that is the point</h2>
 *
 * <p>{@link QuestRequirementContext}, not a bare {@code PlayerRequirementContext}. Asking through the
 * quest context and watching the number climb is what separates "the resource moved" from "the quest
 * system sees the resource move". A test against a bare player context would pass on a platform where
 * quests are still unreachable.
 *
 * <p><b>This paragraph used to say the quest context was the <em>only</em> way a quest's progress
 * could move,</b> because {@code SimulatorModule} had no
 * {@code QuestRequirementDelegateListener} and no code anywhere wrote
 * {@code QuestData.requirementsProgress}. That was true until the quest slice, and it is now false:
 * the platform builds that delegate and hands it to six listeners, so a
 * <em>progress-incremented</em> requirement moves a quest too. The distinction that survives is the
 * one the tests below actually rest on — a state-derived requirement reads the player's own resource
 * and needs no listener at all, and this is the only kind a collection can move — so the
 * {@link QuestRequirementContext} is kept and the reason is narrowed. Nothing in this file is changed:
 * {@link dev.matswuuu.simulator.beeswarm.quest.BssQuestSystemTest#aProgressIncrementedRequirementNowMovesAQuest}
 * covers the mechanism that replaced the one this file used to rule out.
 *
 * <h2>The resource is the shipped one, bound from {@code configs/resource.yml}</h2>
 *
 * <p>{@link CollectionProgressBridge#HONEY_RESOURCE} is a bare string that nothing in the compiler
 * ties to the YAML. A test that built its own {@code GameResourceDefinition} would pass with the
 * config renamed out from under it, so this one binds the real shipped file through the same
 * {@code ConfigurationService} {@code BaseConfigModule.init()} builds. Two tests below exist purely
 * to close that loop from both ends: the bridge's constant, and the resource name
 * {@code quest.yml}'s requirement declares.
 */
class CollectionProgressBridgeTest {

    private static final UUID PLAYER_ID = new UUID(21, 22);
    private static final String WORLD = "bridge-test-world";
    private static final String FIELD = "sunflower";

    private static final double EPSILON = 1e-9;

    /**
     * A capacity no test here can reach, so the first clamp never refuses. The clamps are
     * {@code PollenManagerTest}'s subject; the refusals this file cares about are the second clamp
     * and the infinitive flower, and both need a bank with room in it.
     */
    private static final double CAPACITY = 1e9;

    private RecordingLeaderboardWriter leaderboard;
    private CollectionProgressBridge bridge;
    private GameObjectService gameObjects;
    private RequirementService requirements;

    @BeforeAll
    static void registerTheResourceObjectType() {
        // SimulatorModule.preInit() does exactly this, at line 431, before registerBeans() runs.
        // It is reproduced here because nothing else in a unit test performs it, and without it a
        // player cannot be given a resource at all: SimulatorPlayerInventory.getSection resolves an
        // item's type through GameObject.REGISTRY.getSubtype(item.getClass()), gets null, and
        // addItem throws `NullPointerException: Cannot invoke "String.hashCode()" because <local2>
        // is null` - a message that names nothing. `BssAmuletWiringTest` documents the same trap
        // for the amulet.
        //
        // So this is an environment limit rather than a fixture convenience, and it is also a real
        // ordering fact: the resource credit this class tests only works on a server because
        // preInit() registers the type before anything can hand a player a resource.
        GameObject.REGISTRY.registerSubtype(GameResource.TYPE, GameResource.class);
    }

    @BeforeEach
    void setUp() {
        this.leaderboard = new RecordingLeaderboardWriter();
        this.bridge = TestBridges.recording(this.leaderboard);
        this.gameObjects = new GameObjectService();
        this.gameObjects.registerFactory(new GameResourceFactory());
        this.gameObjects.registerConfig(supplier(GameResourceConfig.class, "simulator.resource"));
        this.requirements = new RequirementService();
        this.requirements.registerHandler(new ResourceRequirementHandler(this.gameObjects));
    }

    // --- the requirement half: a quest requirement visibly advancing ---

    /**
     * The central assertion, and the one the slice exists for. A collection banks honey, the
     * {@code honey} resource rises, and the platform's own handler — reading it through a real
     * {@link QuestRequirementContext} — reports progress that was zero a moment ago. Nothing in the
     * bridge, the funnel or the handler knows a quest exists.
     */
    @Test
    void aPollenCollectionAdvancesAHoneyQuestRequirement() {
        BeeSwarmPlayer player = playerWithHoneyResource();
        QuestRequirementContext quest = questContext(player, honeyRequirement(10.0));
        assertEquals(0.0, progress(quest), "nothing collected yet, so the requirement starts empty");

        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);
        CollectedPollenData collected = collect(funnel, player, 20.0);

        assertTrue(player.getHoney() >= 1.0,
                "the fixture paid no honey, so this would pass without proving anything");
        assertTrue(progress(quest) > 0.0,
                "the requirement did not move: the collection banked honey and the quest still "
                        + "reads zero, which is the exact omission this class closes");
    }

    /**
     * The second pay site. {@code convert} is a different class in a different package behind a
     * different guard, so a bridge wired into only the funnel would pass the test above.
     */
    @Test
    void aHiveConversionAdvancesAHoneyQuestRequirement() {
        BeeSwarmPlayer player = playerWithHoneyResource();
        player.setPollen(1_000.0);
        QuestRequirementContext quest = questContext(player, honeyRequirement(100.0));
        assertEquals(0.0, progress(quest));

        double honey = conversion().convert(player, 40.0);

        assertTrue(honey >= 1.0, "the fixture paid no honey, so this would prove nothing");
        assertTrue(progress(quest) > 0.0, "the hive's honey did not reach the quest requirement");
    }

    /**
     * Crossing the threshold, not just moving off zero. One requirement at ten honey and one at a
     * hundred means a collection can be watched going incomplete → complete, which is the difference
     * between "the counter went up" and "the quest is now claimable".
     */
    @Test
    void enoughHoneyCompletesTheRequirementRatherThanOnlyAdvancingIt() {
        // The requirement is exactly two trips' worth, so this watches the threshold being crossed
        // rather than a requirement being overshot by a single collection - which is the only shape
        // in which "the quest became claimable" is a fact about the boundary.
        BeeSwarmPlayer player = playerWithHoneyResource();
        QuestRequirementContext quest = questContext(player, honeyRequirement(20.0));

        collect(funnel(FieldColor.WHITE, PollenColor.WHITE), player, 20.0);
        assertEquals(10.0, player.getHoney(), EPSILON, "one trip pays half of it as honey");
        assertEquals(0.5, progress(quest), 1e-9);
        assertFalse(this.requirements.isRequirementCompleted(quest, requirementOf(quest)),
                "half a requirement is not a completed quest");

        collect(funnel(FieldColor.WHITE, PollenColor.WHITE), player, 20.0);
        assertEquals(20.0, player.getHoney(), EPSILON);
        assertEquals(1.0, progress(quest), 1e-9);
        assertTrue(this.requirements.isRequirementCompleted(quest, requirementOf(quest)),
                "the second trip reached the requirement exactly, so the quest is claimable");
    }

    /**
     * The bridge's counter, the balance, and the shipped quest requirement — three names, and the
     * question each answers.
     *
     * <p><b>This test replaced a simpler one, and the change is the finding.</b> It used to assert
     * that the bridge credits exactly the resource {@code quest.yml} names. The shop wave collapsed
     * the two honey stores into one, so the bridge no longer credits the balance at all: the pay
     * site's own {@code setHoney} writes it, and the bridge credits a <em>second</em> resource,
     * {@link CollectionProgressBridge#HONEY_EARNED_RESOURCE}, which only ever goes up. A
     * {@code resource} requirement reads a balance, so "have 1000 honey" and "have made 1000 honey"
     * are different lines of the quest tree and the second one needs the counter.
     *
     * <p>So the assertion is now three claims instead of one, and each is stronger than what it
     * replaced: the shipped requirement names the balance (as it always did), the balance is
     * declared, and the counter is declared <em>and seeded</em> — which is the half that was
     * unreachable before, because before this wave there was no counter to seed.
     */
    @Test
    void theBridgeCreditsTheCounterWhileTheShippedQuestRequirementNamesTheBalance() {
        QuestConfig quests = supplier(QuestConfig.class, "simulator.quest").get();

        Set<String> named = new LinkedHashSet<>();
        quests.getBranches().stream()
                .flatMap(branch -> branch.getQuests().stream())
                .flatMap(quest -> quest.getRequirements().stream())
                .forEach(requirement -> named.add(((ResourceRequirement) requirement).getResourceName()));

        assertFalse(named.isEmpty(), "quest.yml declares no resource requirement, so there is "
                + "nothing for the bridge to be checked against");
        assertEquals(Set.of(BeeSwarmPlayer.HONEY_RESOURCE), named,
                "quest.yml names a resource that is not the balance. Every requirement it ships is a "
                        + "'have N honey' line, and a balance is what a resource requirement reads. "
                        + "A MAKE_HONEY line belongs here too and would name "
                        + "CollectionProgressBridge.HONEY_EARNED_RESOURCE instead - which is why the "
                        + "next assertion is about the counter being declared and not about this set "
                        + "staying at one element");
        assertNotEquals(BeeSwarmPlayer.HONEY_RESOURCE,
                CollectionProgressBridge.HONEY_EARNED_RESOURCE,
                "the two resources are two questions - what the player has, and what they were ever "
                        + "paid - and one store under two names would be a balance, which the shop "
                        + "can spend");
    }

    /**
     * Both resources are <em>declared</em>, not merely named. {@code initialResources} is what makes
     * {@code SimulatorPlayerInitializer} hand every player a zeroed resource on login, so a missing
     * entry is a credit that logs an error on every collection instead of paying — for the counter
     * that is a silent loss, because unlike the balance nothing else records it.
     */
    @Test
    void theShippedResourceConfigDeclaresBothTheBalanceAndTheCounter() {
        GameResourceConfig config = supplier(GameResourceConfig.class, "simulator.resource").get();

        Set<String> declared = new LinkedHashSet<>();
        for (GameResourceDefinition definition : config.getResources()) {
            declared.add(definition.getName());
        }
        assertTrue(declared.contains(BeeSwarmPlayer.HONEY_RESOURCE),
                "configs/resource.yml does not declare the balance: " + declared);
        assertTrue(declared.contains(CollectionProgressBridge.HONEY_EARNED_RESOURCE),
                "and does not declare the counter, so every collection would log an error from "
                        + "creditResource instead of crediting anything. The balance is still the "
                        + "shipped file's own entry, so this is the shop wave's addition: " + declared);
        assertTrue(config.getInitialResources().containsKey(BeeSwarmPlayer.HONEY_RESOURCE),
                "and initialResources seeds the balance");
        assertTrue(config.getInitialResources()
                        .containsKey(CollectionProgressBridge.HONEY_EARNED_RESOURCE),
                "and the counter: " + config.getInitialResources());
    }

    /**
     * The two stores for honey are one store, and the counter is beside it rather than in step with
     * it. This test is the replacement the previous version of this file named: it said "when the
     * shop wave collapses them into one, this is the test that should fail", and the wave landed, so
     * it failed and the claim it used to make - that the two agree - became a tautology.
     *
     * <p>What replaces it is three claims that were not checkable before, and each one fails for a
     * different edit:
     *
     * <ul>
     *   <li><b>{@link BeeSwarmPlayerDocument} has no {@code honey} field.</b> A re-added one is a
     *       second store, and the shop could not spend it while {@code getHoney()} read the other
     *       half. Reflection rather than {@code getDeclaredFields().length}, so the failure names
     *       the field.</li>
     *   <li><b>The balance and the counter hold different numbers after the same trip.</b> That is
     *       the whole point of two resources, and it is the assertion the old test's "they agree"
     *       could not make: a bridge that credited the counter with nothing, or credited the
     *       balance a second time, breaks one side of it.</li>
     *   <li><b>Spending the balance leaves the counter alone.</b> A spend is what the shop does, and
     *       it is the event the monolith's accumulating counter had to survive. Here it is done
     *       through {@code subtractResource}, which is the platform's own call that
     *       {@code SimulatorPlayerService.takeItems} makes — the one after the shop's price check.
     *       The old pair of stores made this untestable, because a spend and a collect both moved
     *       the field and only one moved the resource.</li>
     * </ul>
     */
    @Test
    void honeyHasOneStoreAndACounterBesideIt() {
        assertEquals(List.of(), java.util.Arrays.stream(BeeSwarmPlayerDocument.class.getDeclaredFields())
                        .filter(field -> field.getName().equals("honey"))
                        .map(java.lang.reflect.Field::getName).toList(),
                "BeeSwarmPlayerDocument declares a honey field again, so there are two stores: the "
                        + "resource the platform and the shop can see, and a number they cannot. The "
                        + "collapse is what let the shop spend honey at all");

        BeeSwarmPlayer player = playerWithHoneyResource();

        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);
        CollectedPollenData collected = collect(funnel, player, 20.0);
        assertEquals(collected.honey(), player.getHoney(), EPSILON,
                "the funnel banked exactly what it paid, and the balance reads back the same number");
        assertEquals(collected.honey(), honeyEarned(player), EPSILON,
                "and the counter, credited from the same call, holds the same amount");
        assertEquals(collected.honey(), this.leaderboard.total(BssLeaderboardKey.TOTAL_HONEY), EPSILON,
                "and so does the leaderboard criterion, which is the third copy of this number and "
                        + "the one that cannot be reconstructed");

        // The spend. SimulatorPlayerService.takeItems is subtractResource, which is what
        // ShopService.buy calls once a handler has granted the product.
        player.subtractResource(BeeSwarmPlayer.HONEY_RESOURCE, 4.0);
        assertEquals(6.0, player.getHoney(), EPSILON, "a spend lowers the balance");
        assertEquals(collected.honey(), honeyEarned(player), EPSILON,
                "and leaves the counter alone, which is what makes a 'make ten honey' quest a "
                        + "completed quest rather than one that reopens on the next purchase");
        assertEquals(collected.honey(), this.leaderboard.total(BssLeaderboardKey.TOTAL_HONEY), EPSILON,
                "and the criterion with it");

        // And the second pay site still credits the counter, so a player who only ever runs the
        // hive has a counter at all. 40 pollen at rate 1 and 1 honey per pollen is 40 honey, on top
        // of the 6 the trip left behind.
        player.setPollen(1_000.0);
        double hiveHoney = conversion().convert(player, 40.0);
        assertEquals(46.0, player.getHoney(), EPSILON, "6 banked plus the hive's 40");
        assertEquals(collected.honey() + hiveHoney, honeyEarned(player), EPSILON,
                "and the counter accumulated both, which is the one thing a balance cannot do");
    }

    // --- the leaderboard half: per-colour attribution ---

    /**
     * A white flower credits {@code WHITE_POLLEN} and {@code ANY_POLLEN}, and nothing else. The
     * two are written from one call so they cannot disagree about what a collection was worth.
     */
    @Test
    void aWhiteFlowerIsCreditedToWhiteAndToAnyPollen() {
        BeeSwarmPlayer player = playerWithHoneyResource();
        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);

        CollectedPollenData collected = collect(funnel, player, 20.0);

        assertTrue(collected.pollen() >= 1.0, "the fixture banked no pollen");
        assertEquals(collected.pollen(), this.leaderboard.total("WHITE_POLLEN"), EPSILON);
        assertEquals(collected.pollen(), this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN), EPSILON);
        assertFalse(this.leaderboard.wrote("RED_POLLEN"), "a white flower credited a red board");
    }

    /**
     * The per-colour half of the assertion, and why the colour is passed in rather than derived. A
     * red field's flower must credit {@code RED_POLLEN} and leave {@code WHITE_POLLEN} alone; a
     * bridge that wrote one criterion for every colour would pass the test above and fail this one,
     * and every board would show the same player.
     */
    @Test
    void aRedFlowerIsCreditedToRedAndNotToWhite() {
        BeeSwarmPlayer player = playerWithHoneyResource();
        Funnel funnel = funnel(FieldColor.RED, PollenColor.RED);

        CollectedPollenData collected = collect(funnel, player, 20.0);

        assertTrue(collected.pollen() >= 1.0, "the fixture banked no pollen");
        assertEquals(collected.pollen(), this.leaderboard.total("RED_POLLEN"), EPSILON);
        assertEquals(0.0, this.leaderboard.total("WHITE_POLLEN"),
                "a red flower credited the white board — the colour is not reaching the criterion");
        assertEquals(collected.pollen(), this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN), EPSILON,
                "and the any-colour board follows the flower whatever colour it is");
    }

    @Test
    void honeyIsCreditedToTotalHoneyAndNotToAnyPollen() {
        // The whole trip converts, so there is honey and no banked pollen at all. That is what
        // makes the second assertion an assertion: with the default half-conversion the trip banks
        // pollen too, and "honey did not leak into the pollen board" would be indistinguishable
        // from "the pollen board was never written".
        BeeSwarmPlayer player = playerWithHoneyResource(Map.of(BeeStatNames.INSTANT_CONVERSION, 1.0));
        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);

        CollectedPollenData collected = collect(funnel, player, 20.0);

        assertEquals(0.0, collected.pollen(), "the fixture must bank no pollen for this to mean anything");
        assertEquals(20.0, collected.honey(), EPSILON, "and must pay the whole trip as honey");
        assertEquals(collected.honey(), this.leaderboard.total(BssLeaderboardKey.TOTAL_HONEY), EPSILON);
        assertEquals(0.0, this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN),
                "honey leaked into the pollen board");
    }

    /**
     * The credited amount is what reached the bank, not what the trip was worth. With a conversion
     * in play the pre-conversion total is strictly larger, so a bridge reading the wrong number
     * would rank every player on a figure that exists nowhere in the game.
     */
    @Test
    void theCreditedPollenIsTheBankedRemainderNotThePreConversionTotal() {
        BeeSwarmPlayer player = playerWithHoneyResource();

        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);
        CollectedPollenData collected = collect(funnel, player, 20.0);

        double banked = player.getPollen();
        assertTrue(banked >= 1.0, "the fixture banked no pollen");
        assertTrue(banked < 20.0, "half the trip converted, so the bank holds less than the trip was worth");
        assertEquals(banked, this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN), EPSILON,
                "the board is counting the pre-conversion total");
        assertEquals(collected.pollen(), banked, EPSILON,
                "CollectedPollenData and the player's own bank disagree about what was banked");
    }

    /**
     * Both collections land, and both colour boards with them. A bridge that wrote a criterion once
     * per session rather than once per collection would pass the single-collection tests above.
     */
    @Test
    void everyCollectionWritesTheAnyPollenCriterionAlongsideItsColour() {
        BeeSwarmPlayer player = playerWithHoneyResource();
        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);

        collect(funnel, player, 20.0);
        double afterFirst = this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN);
        assertTrue(afterFirst >= 1.0, "the fixture banked no pollen");

        // A second field, not a second trip on the first: one collection costs the flower
        // DEFAULT_FLOWER_DECREASE and a full flower is only three trips, so collecting from the
        // same block again is a barren-flower refusal and reports nothing - which would make this
        // test pass for a reason that has nothing to do with accumulation.
        collect(funnel(FieldColor.WHITE, PollenColor.WHITE), player, 20.0);

        assertEquals(2 * afterFirst, this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN), EPSILON,
                "the any-colour board accumulated both collections");
        assertEquals(2, this.leaderboard.amountsFor("WHITE_POLLEN").size(),
                "and so did the per-colour one — one write per collection, not one per session");
    }

    // --- where the hooks are, which is the part a reader has to be able to check ---

    /**
     * Honey survives the second capacity clamp, so it must be reported there. The clamp returns the
     * empty {@code CollectedPollenData} — a bridge that fired off the return value would report
     * nothing, and a player at capacity would silently stop earning.
     */
    @Test
    void honeyIsReportedEvenWhenThePollenOverflowsAndIsRefused() {
        BeeSwarmPlayer player = playerWithHoneyResource(Map.of(BeeStatNames.INSTANT_CONVERSION, 0.5));
        // Just under capacity, so the trip passes the first clamp and the conversion is what pushes
        // it over the second one.
        player.setPollen(CAPACITY - 1.0);

        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);
        CollectedPollenData collected = collect(funnel, player, 20.0);

        assertEquals(0.0, collected.pollen(), "the trip was refused, so no pollen was banked");
        assertEquals(0.0, this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN),
                "and no pollen was credited for pollen the player never received");
        assertTrue(this.leaderboard.total(BssLeaderboardKey.TOTAL_HONEY) > 0.0,
                "the honey was banked before the clamp refused the pollen, and the player can see "
                        + "it on their own balance — the leaderboard has to agree");
    }

    /**
     * The other half of that asymmetry, and why the pollen hook sits under {@code !infinitive}: an
     * infinite reservoir converts its pollen to honey and banks no pollen at all, so crediting
     * pollen there would rank a player on pollen they never held. Mirrors
     * {@code PollenManagerTest.anInfinitiveFlowerReportsItsPollenButDoesNotBankIt} for the
     * bridge's half.
     */
    @Test
    void anInfinitiveFlowerReportsItsHoneyAndNoPollen() {
        BeeSwarmPlayer player = playerWithHoneyResource(Map.of(BeeStatNames.INSTANT_CONVERSION, 1.0));

        Funnel funnel = funnel(FieldColor.INFINITIVE, PollenColor.WHITE);
        CollectedPollenData collected = collect(funnel, player, 20.0);

        assertTrue(collected.honey() >= 1.0, "an infinite flower still pays its honey");
        assertEquals(0.0, player.getPollen(), "and banks no pollen");
        assertEquals(0.0, this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN),
                "pollen that was never banked was credited to a board");
        assertTrue(this.leaderboard.total(BssLeaderboardKey.TOTAL_HONEY) > 0.0);
    }

    /**
     * The funnel's sub-unit gate, and the reason the hook sits inside the {@code honey >= 1} guard
     * rather than after it. {@code PollenManager} banks honey only at one or more, so a trip that
     * converts to a fraction is a trip the player never received anything for — and a bridge
     * reporting it would put the leaderboard permanently ahead of every player's balance, by an
     * amount that grows with every swing they take.
     *
     * <p><b>This test was added because a mutation run proved it was missing.</b> Hoisting the hook
     * out of the guard failed nothing: the only sub-unit honey anywhere in this class came from the
     * hive, which has a different guard, so the funnel's was never exercised. Every other amount
     * these tests pay is a whole number, which is the same vacuity in a different costume.
     */
    @Test
    void theFunnelReportsNoHoneyForATripThatPaidLessThanOne() {
        // Half of twenty converts to ten, and HONEY_PER_POLLEN scales that to half a honey.
        BeeSwarmPlayer player = playerWithHoneyResource(Map.of(
                BeeStatNames.INSTANT_CONVERSION, 0.5,
                BeeStatNames.HONEY_PER_POLLEN, 0.05));
        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);

        CollectedPollenData collected = collect(funnel, player, 20.0);

        assertEquals(0.5, collected.honey(), EPSILON, "the trip converted to half a honey");
        assertEquals(0.0, player.getHoney(), EPSILON, "which the funnel did not bank");
        assertEquals(0.0, this.leaderboard.total(BssLeaderboardKey.TOTAL_HONEY),
                "and which must not be reported either - the leaderboard would otherwise run ahead "
                        + "of every player's own balance by a fraction per swing");
        // The pollen half is unaffected: the trip still banked its remainder, so the pollen boards
        // are correct. This is the asymmetry that makes the gate worth pinning rather than
        // filtering the whole call.
        assertEquals(collected.pollen(), this.leaderboard.total(BssLeaderboardKey.ANY_POLLEN), EPSILON);
    }

    /**
     * A refused collection reports nothing at all. The first clamp returns before any payout, and
     * so do the early exits — a bare flower, no field, too few bees. This is the assertion that
     * fails if the bridge is hoisted to the top of the method to make it harder to forget.
     */
    @Test
    void aRefusedCollectionReportsNothing() {
        BeeSwarmPlayer player = playerWithHoneyResource();
        player.setPollen(CAPACITY);

        Funnel funnel = funnel(FieldColor.WHITE, PollenColor.WHITE);
        CollectedPollenData collected = collect(funnel, player, 20.0);

        assertEquals(0.0, collected.honey());
        assertEquals(0.0, collected.pollen());
        assertTrue(this.leaderboard.isEmpty(),
                "a full player collected nothing and the leaderboard was told about it: "
                        + this.leaderboard.criteria());
    }

    /**
     * The sub-unit gates, which are the two places a floor of the bridge's own would silently
     * discard real income. The funnel pays honey only at {@code >= 1} and banks pollen only at
     * {@code >= 1}; the hive pays honey for <em>any</em> positive conversion, and the bridge must
     * not re-gate there — the player's own balance already holds the amount, so dropping it would
     * leave the two stores disagreeing by a fraction on every spin.
     */
    @Test
    void theHivePaysAndReportsHoneyBelowOne() {
        // CONVERT_RATE is read bare and is a `flat` multiplier over the production, so a thousandth
        // of a unit of production lands well under one honey. The hive has no floor of its own -
        // `converted > 0` is its whole guard - so unlike the funnel this amount is real income.
        BeeSwarmPlayer player = playerWithHoneyResource(Map.of(BeeStatNames.CONVERT_RATE, 0.001));
        player.setPollen(100.0);

        double honey = conversion().convert(player, 1.0);

        assertTrue(honey > 0.0 && honey < 1.0,
                "the fixture must land under one honey, got " + honey);
        assertEquals(honey, player.getHoney(), EPSILON, "the player was paid it");
        assertEquals(honey, honeyEarned(player), EPSILON,
                "and the counter recorded it, so a 'make ten honey' quest can see a total rather "
                        + "than a balance");
        assertEquals(honey, this.leaderboard.total(BssLeaderboardKey.TOTAL_HONEY), EPSILON,
                "and the leaderboard was told about it too. A floor inside the bridge would drop "
                        + "this and the test above would not notice, because every other amount here "
                        + "is a whole number");
    }

    /**
     * <b>This test used to assert the opposite, and the change is the finding.</b>
     *
     * <p>It was written during Task 20 as a pin on a defect: {@code ResourcePlayer.addResource} is
     * {@code existingValue.add(value); existingValue.setMin(BigNumber.ZERO);}, and
     * {@code BigNumber.compareTo} was {@code if (exponent != other.exponent) return
     * Long.compare(exponent, other.exponent);}. {@code normalize()} keeps every non-zero mantissa in
     * {@code [1, 10)}, so exponent order is magnitude order and that comparison is correct for two
     * non-zero numbers — it is wrong only against zero, which {@code normalize()} leaves
     * unnormalised. So a total of {@code 0.001} was {@code (1.0, -3)}, its exponent differed from
     * {@code ZERO}'s {@code 0}, {@code compareTo} answered "less than zero" without looking at the
     * mantissa, and {@code setMin} set the total back to zero. The bridge banked sub-unit honey and
     * the resource did not.
     *
     * <p><b>simulator-core fixed it</b> — {@code compareTo} now decides a zero operand by the other
     * operand's <em>sign</em>, compares sign before magnitude, and only falls back to mantissas when
     * the exponents are equal. The pinned artifact is
     * {@code dev.matswuuu.simulator:commons:1.0.0-SNAPSHOT} at sha1-prefix
     * {@code 12aa799585c7a30ee8bb56e70ae6fa415adaacf7}, published mid-session on 2026-09-30 and
     * picked up by the build. {@code dev.matswuuu.simulator.beeswarm.stat.StatNormalizerClampTest}
     * is the wider version of the same fix, across all fifty-six declared stats and three
     * fractional stat bonuses rather than one resource credit.
     *
     * <p>So the assertion is now the positive one, and it is strictly stronger than the pin it
     * replaces: the pin said "the credit is lost", this says "the credit arrives, and it arrives at
     * the value the bridge computed" — the number the funnel earned, not merely a non-zero.
     *
     * <p><b>This now asserts the counter, and the balance is asserted by
     * {@link #honeyHasOneStoreAndACounterBesideIt()}.</b> The bridge no longer credits the balance
     * — the pay site's own {@code setHoney} writes it, and the two used to be two stores — so the
     * credit this test is about lands on {@code honey-earned}. That is the resource a
     * {@code MAKE_HONEY} quest reads, and it is the one a sub-unit amount is most dangerous on:
     * unlike the balance, a counter cannot be reconstructed from anything else.
     */
    @Test
    void aResourceTotalBelowOneReachesTheResource() {
        BeeSwarmPlayer player = playerWithHoneyResource(Map.of(BeeStatNames.CONVERT_RATE, 0.001));
        player.setPollen(100.0);
        double honey = conversion().convert(player, 1.0);

        assertTrue(honey > 0.0 && honey < 1.0, "the fixture must land under one honey");
        assertEquals(honey, honeyEarned(player), EPSILON,
                "and the sub-unit credit reaches the counter at the value the funnel earned. "
                        + "BigNumber.compareTo used to compare exponents before mantissas, so 0.001 "
                        + "was (1.0, -3), compared as less than ZERO, and addResource's setMin wiped "
                        + "it; simulator-core fixed that and this is the guard against a reversion. "
                        + "If this reads 0.0, the fix is gone - do NOT route around it in the "
                        + "bridge, which is what the old version of this test was written to "
                        + "prevent.");
        assertEquals(honey, honeyResource(player), EPSILON,
                "and the balance holds the same amount, because the hive's own setHoney banked it "
                        + "there and the bridge did not touch it. Two resources and two jobs: a "
                        + "double credit here would be a silent one, with no exception and no log");
    }

    // --- the criteria themselves ---

    /**
     * The three criterion names are the monolith's, and {@code pollen} composes over the whole
     * enum. A board in {@code configs/leaderboard.yml} ranks by one of these strings, so a rename
     * is a data migration rather than a refactor.
     */
    @Test
    void theCriteriaAreTheMonolithsNames() {
        assertEquals("TOTAL_HONEY", BssLeaderboardKey.TOTAL_HONEY);
        assertEquals("ANY_POLLEN", BssLeaderboardKey.ANY_POLLEN);
        for (PollenColor color : PollenColor.values()) {
            assertEquals(color.name() + "_POLLEN", BssLeaderboardKey.pollen(color));
        }
    }

    // --- the composition root, which no unit test can invoke ---

    /**
     * The wiring, asserted from the composition root's source.
     *
     * <p>Everything else in this file constructs the bridge itself, so a {@code registerBeans()}
     * that forgot to build one — or built one and passed it to only one of the two pay sites —
     * would leave this whole class green and production with no income at all. Nothing can invoke
     * {@code registerBeans()} without a live server, so this reads the file, which is the same
     * technique {@code BssItemWiringTest} uses for the twelve item registrations and for the same
     * reason.
     *
     * <p>It asserts the three things that are individually silent: that the bridge is constructed,
     * that the statistic service reaches it through {@link StatisticLeaderboardWriter} rather than
     * through a no-op, and that <b>both</b> pay sites take it.
     */
    @Test
    void theCompositionRootBuildsOneBridgeAndGivesItToBothPaySites() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        int bridge = registerBeans.indexOf("new CollectionProgressBridge(");
        assertTrue(bridge >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer builds a CollectionProgressBridge. "
                        + "Every test in this class constructs its own, so nothing else would fail: "
                        + "the server would bank pollen and honey and report neither.\n" + registerBeans);

        int writer = registerBeans.indexOf("new StatisticLeaderboardWriter(");
        assertTrue(writer > bridge,
                "the bridge must be built over the platform's statistic service, not over a no-op:\n"
                        + registerBeans);
        int statisticService = registerBeans.indexOf("IPlayerStatisticService.class");
        assertTrue(statisticService > writer,
                "StatisticLeaderboardWriter takes IPlayerStatisticService.class from CoreApi - the "
                        + "only handle this project has on it, since LeaderboardService holds one "
                        + "privately and is read-only:\n" + registerBeans);

        int conversion = registerBeans.indexOf(
                "new PollenConversionService(this.beeController, collectionProgress)");
        int funnel = registerBeans.indexOf("new PollenManager(fieldService, new Random(), collectionProgress)");
        assertTrue(conversion > bridge,
                "PollenConversionService takes the bridge. Without it the hive's honey is invisible "
                        + "to the quest system and the leaderboard:\n" + registerBeans);
        assertTrue(funnel > conversion,
                "and so does PollenManager, which is the only production path to banked pollen:\n"
                        + registerBeans);
    }

    // --- fixtures ---

    /**
     * A player holding both real {@code honey} resources, seeded the way
     * {@code SimulatorPlayerInitializer} seeds them on login.
     *
     * <p>{@code rates} sets the <b>final</b> value of each rate, not an addition to it. A test that
     * wanted to override one would reach for {@code registerStatProvider}, and that would silently
     * do nothing here: {@code SimulatorPlayer}'s default {@code statNormalizer} is
     * {@code (stat, _) -> new BigNumber(stat.getValue())}, which <b>discards the composed value
     * and returns the base stat's own</b>. {@code getStatValue} sums the base and every
     * {@code canMerge} provider match, computes {@code result}, and then hands {@code result} to a
     * normalizer that ignores its second argument. {@code StatService.registerStats} installs a
     * real one at boot, so a provider is the right mechanism in production and a no-op in a unit
     * test - a bonus provider reading as zero rather than as an error, which is the shape of defect
     * this project keeps meeting. So every name the collection funnel reads is registered once, at
     * the value the test wants.
     */
    private BeeSwarmPlayer playerWithHoneyResource() {
        return playerWithHoneyResource(Map.of());
    }

    private BeeSwarmPlayer playerWithHoneyResource(Map<String, Double> rates) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);

        // The inventory limits, from the shipped config and by the route production uses.
        // SimulatorPlayerInventory.addItem refuses an item once its section is at the limit, and
        // defaultItemLimit is an int that defaults to 0 - so without this the resource is dropped
        // and the player has none, which would make every assertion below pass for the wrong
        // reason. SimulatorPlayerService.initializeInventory is what sets it on a server, and
        // SimulatorPlayerInitializer calls that before it seeds any resource, so the order is right
        // in production and only has to be reproduced here.
        PlayerConfig playerConfig = supplier(PlayerConfig.class, "simulator.player").get();
        player.getInventory().setLimits(new HashMap<>(playerConfig.getInventoryBaseLimits()));
        player.getInventory().setDefaultItemLimit(playerConfig.getDefaultItemLimit());

        // BOTH honey resources, seeded the way SimulatorPlayerInitializer seeds them: one per
        // GameResourceDefinition in simulator.resource, each at initialResources (0). The balance is
        // what the pay site banks; the counter is what this class's bridge credits. A fixture that
        // seeded only the balance would reach creditResource's missing-resource branch on every
        // collection, which logs and returns - so every honeyEarned() assertion here would be
        // reading a resource the player does not have.
        for (String resourceName : List.of(BeeSwarmPlayer.HONEY_RESOURCE,
                CollectionProgressBridge.HONEY_EARNED_RESOURCE)) {
            GameResource resource = this.gameObjects.create(resourceName);
            resource.setValue(BigNumber.ZERO.copy());
            assertTrue(player.addResource(resource) == resource,
                    "the fixture could not place the " + resourceName + " resource - "
                            + "defaultItemLimit is " + playerConfig.getDefaultItemLimit()
                            + " and inventoryBaseLimits is " + playerConfig.getInventoryBaseLimits());
        }

        for (String name : RATE_NAMES) {
            player.registerStat(flat(name, rate(name, rates)));
        }
        // Not a chain rate: the bank size the two capacity clamps read, and the one number here
        // that is a fixture's choice rather than the config's. The shipped CAPACITY is 0.0 - the
        // monolith's own value - and a player who can hold nothing has every collection refused.
        player.registerStat(flat(BeeStatNames.CAPACITY, CAPACITY));
        return player;
    }

    /**
     * The default for one rate, and every default here is a decision about what a 20-pollen trip is
     * worth.
     *
     * <p><b>The {@code 1.0} group is the trip's own worth.</b> {@code StatHolder.calculate} is
     * {@code value * statValue(POLLEN) * statValue(<COLOR>_POLLEN)}, so a colour multiplier left at
     * zero makes the whole trip worth nothing — and a fixture that does that produces
     * {@code CollectedPollenData[honey=0.0, pollen=0.0]} with a <em>non-null source</em>, which looks
     * like a successful collection that happened to pay nothing rather than a broken fixture.
     * {@code HONEY_PER_POLLEN} and {@code CONVERT_RATE} are {@code 1} for the same reason, and
     * {@code simulator.stat} declares all of them so.
     *
     * <p><b>{@code INSTANT_CONVERSION} is {@code 0.5}, and that is the load-bearing one.</b> Every
     * rate is read bare, so a chain of all zeros pays <em>no honey at all</em> — the trip's pollen
     * is banked whole and the honey is zero — and a fixture built that way can only ever assert
     * about pollen. Half converts, so the default trip is worth 10 honey and banks 10 pollen, and
     * both halves of the bridge have something to report.
     *
     * <p>Everything else is {@code 0.0}: {@code GOO} and {@code GOO_CONVERSION} (a non-goo flower
     * skips both of those chain steps entirely), the per-colour conversion, and the four crit names,
     * so no crit is ever rolled.
     */
    private static double rate(String name, Map<String, Double> overrides) {
        Double override = overrides.get(name);
        if (override != null) {
            return override;
        }
        if (WORTH_ONE.contains(name)) {
            return 1.0;
        }
        return name.equals(BeeStatNames.INSTANT_CONVERSION) ? 0.5 : 0.0;
    }

    /** The names whose default is {@code 1.0}. See {@link #rate}. */
    private static final Set<String> WORTH_ONE = Set.of(
            BeeStatNames.POLLEN,
            BeeStatNames.pollen(PollenColor.WHITE),
            BeeStatNames.pollen(PollenColor.RED),
            BeeStatNames.HONEY_PER_POLLEN,
            BeeStatNames.CONVERT_RATE);

    /**
     * Every name the collection funnel reads, all of them unconditionally:
     * {@code POLLEN} and the two colour multipliers through {@code calculate}, the seven chain
     * rates, the two crit chances and two crit powers through {@code CalculationUtil.crit}, and
     * {@code CAPACITY} through {@code getCapacity}. A name left out is an
     * {@code IllegalStateException} from inside the chain rather than a test that quietly means
     * something else.
     */
    private static final List<String> RATE_NAMES = List.of(
            BeeStatNames.POLLEN,
            BeeStatNames.pollen(PollenColor.WHITE),
            BeeStatNames.pollen(PollenColor.RED),
            BeeStatNames.HONEY_PER_POLLEN,
            BeeStatNames.CONVERT_RATE,
            BeeStatNames.GOO,
            BeeStatNames.GOO_CONVERSION,
            BeeStatNames.INSTANT_CONVERSION,
            BeeStatNames.instantConversion(PollenColor.WHITE),
            BeeStatNames.instantConversion(PollenColor.RED),
            BeeStatNames.CRITICAL_CHANCE,
            BeeStatNames.CRITICAL_POWER,
            BeeStatNames.SUPER_CRITICAL_CHANCE,
            BeeStatNames.SUPER_CRITICAL_POWER);

    /** The balance, which the pay site banks and the shop spends. */
    private static double honeyResource(BeeSwarmPlayer player) {
        return player.requireResource(BeeSwarmPlayer.HONEY_RESOURCE).getValue().toDouble();
    }

    /** The counter, which the bridge credits and nothing ever subtracts from. */
    private static double honeyEarned(BeeSwarmPlayer player) {
        return player.requireResource(CollectionProgressBridge.HONEY_EARNED_RESOURCE)
                .getValue().toDouble();
    }

    private PollenConversionService conversion() {
        return new PollenConversionService(new TestBees.StubController(), this.bridge);
    }

    /**
     * A field service and a funnel over the <em>same</em> service, because
     * {@code PollenManager} resolves a flower back to its field through the service it was given
     * and a flower taken from a second, identically-shaped service would not be found.
     */
    private Funnel funnel(FieldColor fieldColor, PollenColor pollenColor) {
        Field field = new Field(FIELD, 0, 0, fieldColor, Map.of(pollenColor, 100.0),
                new FieldArea(WORLD, new V3(0, 64, 0), 1, 0));
        FieldService fields = new FieldService(TestWorldIds.NAMED, List.of(field));
        return new Funnel(new PollenManager(fields, new FixedRoll(), this.bridge),
                fields.getField(FIELD).getFlowers().get(0));
    }

    /** {@code TOOL} so the barren-flower exemption is not in play; the source is not under test. */
    private static CollectedPollenData collect(Funnel funnel, BeeSwarmPlayer player, double amount) {
        return funnel.manager().collectPollen(player, funnel.flower(), PollenSource.TOOL,
                PollenCalculation.fixed(amount));
    }

    private record Funnel(PollenManager manager, FlowerBlock flower) {
    }

    private QuestRequirementContext questContext(BeeSwarmPlayer player, Requirement requirement) {
        QuestData questData = new QuestData();
        questData.setId("bridge-test-quest");
        // The setter, not the getter: QuestData.getRequirements() is the HasRequirements Set view,
        // and the Map behind it has no getter of its own. This is the same call
        // QuestService.normalizeQuest makes.
        questData.setRequirements(Map.of(requirement.getId(), requirement));
        return new QuestRequirementContext(player, questData);
    }

    private static ResourceRequirement honeyRequirement(double value) {
        ResourceRequirement requirement = new ResourceRequirement();
        requirement.setId("honey-requirement");
        requirement.setResourceName(BeeSwarmPlayer.HONEY_RESOURCE);
        requirement.setValue(new BigNumber(value));
        return requirement;
    }

    private static Requirement requirementOf(QuestRequirementContext context) {
        return context.getQuest().getRequirements().iterator().next();
    }

    private double progress(QuestRequirementContext context) {
        return this.requirements.getRequirementProgress(context, requirementOf(context));
    }

    /**
     * A bound config supplier for one shipped prefix, built the way
     * {@code BaseConfigModule.init()} builds one: the platform's mapper, the classpath provider,
     * the {@code dev} profile, then {@code reload()}.
     */
    private static <T> ConfigSupplier<T> supplier(Class<T> configClass, String prefix) {
        ConfigFormatRegistry registry = ConfigFormatRegistry.defaultRegistry();
        ConfigurationService service = new ConfigurationService(
                ConfigResourcesTest.platformConfigMapper(), registry);
        service.registerProvider(new ClasspathConfigProvider("configs", registry));
        service.setProfiles("dev");
        ConfigSupplier<T> supplier = service.registerConfig(configClass, prefix);
        service.reload();
        return supplier;
    }

    // --- the two stat shapes ---

    /**
     * Everything is registered {@code flat} here, which is what {@code simulator.stat} calls the
     * two base multipliers and {@code CAPACITY}. {@link PercentStat} exists in this file only so
     * that a future test wanting a {@code percent} registration has the obvious neighbour to copy
     * rather than reaching for {@code new FlatStat()} with the wrong semantics — the one shape this
     * project has been bitten by.
     */
    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    /** A {@link Random} that always rolls {@code 0.5}, so no crit is ever a dice result. */
    private static final class FixedRoll extends Random {

        @Override
        public double nextDouble() {
            return 0.5;
        }

    }

}
