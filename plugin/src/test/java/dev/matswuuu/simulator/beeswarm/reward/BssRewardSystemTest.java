package dev.matswuuu.simulator.beeswarm.reward;

import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.jelly.JellyItemFactory;
import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem;
import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItemFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructure;
import dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructureService;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.reward.RewardService;
import dev.matswuuu.simulator.reward.config.GameObjectReward;
import dev.matswuuu.simulator.reward.handler.player.GameObjectRewardHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The reward system, established against the jar rather than against the monolith's class names.
 *
 * <h2>The finding this class exists to pin</h2>
 *
 * <p>Task 37 refused the {@link StructureType#DISPENSER} press rule with the words <em>"the reward
 * system … {@code dev.matswuuu.beeswarm.reward.RewardService} does not exist here"</em>. Read with
 * {@code javap} against the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} build
 * 1020, that is <b>true and irrelevant</b>: the platform has a whole reward subsystem under
 * {@code dev.matswuuu.simulator.reward} — {@code RewardService}, {@code RewardHandler},
 * {@code GameObjectRewardHandler}, {@code StatRewardHandler}, {@code RewardTarget},
 * {@code HasRewards}, {@code RewardDescription}, {@code config.Reward}/{@code StatReward}/
 * {@code GameObjectReward} and its own Jackson {@code RewardMixin}. {@code SimulatorModule.preInit()}
 * builds {@code new RewardService()} and registers the two handlers, and
 * {@code SimulatorPlayer implements RewardTarget}. Every one of the monolith's seventeen non-binder
 * reward classes is either that subsystem or a {@code GameObjectReward} row handed to it.
 *
 * <p>So there is no {@link dev.matswuuu.simulator.beeswarm.reward.RewardService} here, and
 * {@link #thisRepositoryShipsNoSecondRewardSubsystem()} asserts that it stays that way rather than
 * leaving it to a later slice's judgement.
 *
 * <h2>The end-to-end claim, and what proves it</h2>
 *
 * <p>{@link #aPressHandsOutEveryItemThroughThePlatformsOwnHandler()} builds the platform's real
 * {@code RewardService}, registers the platform's real {@code GameObjectRewardHandler} against a
 * real {@link GameObjectService} holding the <b>shipped</b> {@code jelly.yml} catalogue and a real
 * {@link BeeSwarmPlayerService}, registers the dispenser rule in a real {@link StructureService},
 * presses, and then reads the player's inventory. Nothing is mocked and no stub stands in for the
 * payout: if the platform's handler did not run, the jelly would not be there.
 *
 * <p>It uses a hand-built table rather than the shipped one, and the reason is the slice that followed
 * this one. {@link #theShippedTablePaysAnAntPassIntoTheInventory()} presses the SHIPPED table — which
 * names {@code ant-pass} — and that name has been a {@code GameObject} since
 * {@code simulator.beeswarm.item.base.other} declared it, so the shipped press pays and this test's
 * original subject is one entry further out. {@code royal-jelly} stays the resolvable half here
 * because the refusal tests need a name that DOES resolve next to one that does not, and
 * {@code stinger} — the name that does not, and which three of the five shipped ant-challenge reward
 * bands carry — is named in both.
 *
 * <h2>No {@code @BeforeAll} stat fixture, deliberately</h2>
 *
 * <p>{@code BssTestConfigs.withRealStats} is needed wherever a test reads {@code getStatValue}. This
 * one grants an item and never reads a composed stat, so adding the fixture would be
 * {@code StatService.registerStats} running for no assertion — and the normaliser it installs is the
 * source of the repo's one JVM-wide {@code BigNumber.ZERO} trap.
 */
class BssRewardSystemTest {

    @BeforeAll
    static void registerTheJellyInTheGlobalObjectRegistry() {
        // GameObject.REGISTRY is a JVM-wide one-shot map and SimulatorPlayerInventory.getSection
        // reads it: without the entry the first addItem throws a NullPointerException naming nothing.
        // BssJellyWiringTest installs the same line, and registerSubtype is idempotent here.
        GameObject.REGISTRY.registerSubtype(BssJelly.TYPE, BssJelly.class);
    }

    // ------------------------------------------------------------------ the payout

    /**
     * The acceptance claim, end to end: a press on a dispenser hands the items over.
     *
     * <p>Every collaborator is a real one and the assertion reads the player's inventory, so this
     * cannot pass on a wiring that exists but pays nothing. Two quantities are asserted — the rule's
     * {@code items:} translation and the platform handler's {@code setQuantity} — because they are
     * two different lines and either could be the one that drops the amount.
     */
    @Test
    void aPressHandsOutEveryItemThroughThePlatformsOwnHandler() {
        BeeSwarmPlayer player = player();
        GameObjectService catalogue = jellyCatalogue();
        StructureService structures = structuresWith(catalogue);

        Structure dispenser = dispenser(Map.of("royal-jelly", 2L, "star-jelly", 5L));
        structures.register(StructureType.DISPENSER,
                new DispenserStructureService(rewardService(catalogue), catalogue));

        assertEquals(StructureService.Outcome.ACTIVATED, structures.press(player, dispenser),
                "a table naming two game objects this build has is paid in full");

        BssJelly royal = assertInstanceOf(BssJelly.class,
                player.getInventory().getItem("royal-jelly").orElse(null),
                "GameObjectRewardHandler reached SimulatorPlayerService.addItem with the created "
                        + "object - this is the whole claim of the slice");
        assertEquals(2.0, royal.getQuantity().toDouble(),
                "GameObjectReward.setQuantity(BigNumber) became CountableItem.setQuantity on the "
                        + "jelly the handler built");

        BssJelly star = assertInstanceOf(BssJelly.class,
                player.getInventory().getItem("star-jelly").orElse(null));
        assertEquals(5.0, star.getQuantity().toDouble(),
                "and every entry, not just the first: RewardService.reward walks the collection and "
                        + "finds a handler per row");
    }

    /**
     * <b>The shipped press pays, and this is the test the item slice exists for.</b>
     *
     * <p>It was {@code theShippedTableNamesAnItemThisBuildDoesNotHaveAndSaysSo}: the shipped table
     * names {@code ant-pass}, {@code ant-pass} was not a game object, and a press was
     * {@code NO_REWARD}. That was the correct refusal then and it is false now, so the row changed
     * rather than the assertion — and the assertion got <b>stronger</b>, from "the log explains why
     * nothing was handed out" to "an ant pass is in the player's inventory afterwards".
     *
     * <p>Everything else about it is unchanged and deliberate: the real {@link RewardService} with the
     * platform's own {@code GameObjectRewardHandler}, a real {@link GameObjectService}, a real
     * {@link StructureService}, the shipped {@link DispenserStructure}, and no mock anywhere. The
     * quantity is asserted as well as the presence, because the rule's {@code amount → quantity}
     * translation and the handler's {@code setQuantity} are two different lines and a reward that
     * arrived with the wrong count would still be "in the inventory".
     */
    @Test
    void theShippedTablePaysAnAntPassIntoTheInventory() {
        BeeSwarmPlayer player = player();
        GameObjectService catalogue = catalogue();
        StructureService structures = structuresWith(catalogue);
        structures.register(StructureType.DISPENSER,
                new DispenserStructureService(rewardService(catalogue), catalogue));

        Structure dispenser = shippedDispenser();

        assertEquals(Map.of("ant-pass", 1L), ((DispenserStructure) dispenser).getItems(),
                "the shipped table is the monolith's dispenser.yml verbatim, restored by Task 53 "
                        + "after Task 37 dropped the key along with its reader");
        assertEquals(StructureService.Outcome.ACTIVATED, structures.press(player, dispenser),
                "the rule ran and there was something it could hand over: `ant-pass` is a game object "
                        + "again, declared by simulator.beeswarm.item.base.other");
        BssOtherItem pass = player.getInventory().<BssOtherItem>getItem("ant-pass")
                .orElse(null);
        assertInstanceOf(BssOtherItem.class, pass,
                "and the ant pass is IN THE INVENTORY - not logged, not created and dropped, held. "
                        + "GameObjectRewardHandler does create(name) then playerService.addItem, so "
                        + "this is the platform's own handler having run for real");
        assertEquals(1.0, pass.getQuantity().toDouble(),
                "at the table's own quantity of 1. The rule reads `items: {ant-pass: 1}` into a "
                        + "GameObjectReward and the handler setQuantity'd it, and both halves are "
                        + "separate lines - a rule that passed the wrong number would still put an "
                        + "item here");
    }

    /**
     * A table naming an item this build does not have still refuses whole — and {@code stinger} is
     * the standing example, because it is <b>not</b> the ant pass's family.
     *
     * <p>{@code stinger} is a monolith {@code item.craftable.usable.boost} {@code StatBoosterItem}
     * carrying {@code duration: 30} and a {@code BEE_ATTACK: percentage 0.5} buff, in
     * {@code beeswarm/item/usable/boostItem.yml} — a different file on a prefix this repository does
     * not have. It is what three of the five shipped ant-challenge reward bands carry, so one refused
     * band is worth three unpayable ones; {@code BssShopTest} still lists it {@code NOT_REGISTERED},
     * and that is now a true statement about production rather than a stale row.
     */
    @Test
    void aTableNamingStingerIsRefusedAndSaysSo() {
        BeeSwarmPlayer player = player();
        GameObjectService catalogue = catalogue();
        StructureService structures = structuresWith(catalogue);
        structures.register(StructureType.DISPENSER,
                new DispenserStructureService(rewardService(catalogue), catalogue));

        assertEquals(StructureService.Outcome.NO_REWARD,
                structures.press(player, dispenser(ordered("stinger", 1L, "royal-jelly", 2L))),
                "the rule ran and had nothing it could hand over - a different statement from "
                        + "RULE_NOT_PORTED, which would mean no rule exists");
        assertTrue(player.getInventory().getItem("stinger").isEmpty(),
                "and nothing was added: the refusal happens before RewardService.reward, not after it");
    }

    /**
     * One unknown name refuses the whole table.
     *
     * <p>The alternative was to pay the resolvable half. It is refused instead because a partial
     * payout is invisible — this project has no i18n layer, so the player is told nothing either way
     * — and a press that quietly skipped a declared item reads as a press that worked.
     */
    @Test
    void oneUnknownNameRefusesTheWholeTableRatherThanPayingTheRest() {
        BeeSwarmPlayer player = player();
        GameObjectService catalogue = catalogue();
        StructureService structures = structuresWith(catalogue);
        structures.register(StructureType.DISPENSER,
                new DispenserStructureService(rewardService(catalogue), catalogue));

        // royal-jelly and ant-pass BOTH resolve here and stinger does not. Before this slice the
        // second entry WAS ant-pass-as-unknown, which made the test quietly weaker the moment
        // ant-pass became buildable: it would have kept passing while no longer proving that the
        // refusal is about the UNKNOWN name rather than about anything else in the table. Pinning the
        // resolvable pair and moving the unknown to stinger keeps the claim the test was written for,
        // and asserts the same three lines it asserted before.
        Structure dispenser = dispenser(ordered("royal-jelly", 2L, "stinger", 1L));

        assertEquals(StructureService.Outcome.NO_REWARD, structures.press(player, dispenser));
        assertTrue(player.getInventory().getItems(BssJelly.class).isEmpty(),
                "royal-jelly resolved and was NOT handed out: a partial payout would be invisible, "
                        + "and the log names every missing name instead");
    }

    /**
     * An empty table is a refusal, not a silent success.
     *
     * <p>Unreachable from the shipped config — {@code StructureDefinition.toStructure()} refuses a
     * {@code DISPENSER} with no {@code items} at boot — and reachable from a hand-built structure,
     * which is what this is. The branch is live code rather than dead code, so it is covered.
     */
    @Test
    void anEmptyTableIsARefusalAndNotASilentSuccess() {
        BeeSwarmPlayer player = player();
        GameObjectService catalogue = jellyCatalogue();
        StructureService structures = structuresWith(catalogue);
        structures.register(StructureType.DISPENSER,
                new DispenserStructureService(rewardService(catalogue), catalogue));

        assertEquals(StructureService.Outcome.NO_REWARD,
                structures.press(player, dispenser(Map.of())));
    }

    /**
     * A refusal still costs the cooldown, which is the monolith's and {@code press}'s rule for
     * every outcome but {@code ACTIVATED}.
     *
     * <p>Worth its own assertion because {@code NO_REWARD} is a value this slice added: an outcome
     * enum that grew a member after {@code press} was written is exactly where the "charged
     * whatever came back" invariant could quietly stop holding, and the failure would be a player
     * who can re-press a dispenser every tick.
     */
    @Test
    void aRefusedPressStillCostsTheCooldown() {
        BeeSwarmPlayer player = player();
        GameObjectService catalogue = catalogue();
        StructureService structures = structuresWith(catalogue);
        structures.register(StructureType.DISPENSER,
                new DispenserStructureService(rewardService(catalogue), catalogue));
        // The shipped STRUCTURE - id, point and the two-hour cooldown - with a table this build
        // cannot pay. Using the shipped table itself stopped being a refusal when ant-pass became a
        // game object, and quietly dropping the second assertion would have left the "charged
        // whatever came back" invariant covered only for NO_FIELD and RULE_NOT_PORTED.
        Structure dispenser = new DispenserStructure(StructureType.DISPENSER, "ant-pass-dispenser",
                "ant-pass-disp", 7_200_000L, Map.of("stinger", 1L));

        assertEquals(StructureService.Outcome.NO_REWARD, structures.press(player, dispenser));
        assertEquals(7_200_000L, player.getStructureCooldowns().get("ant-pass-dispenser"),
                "the shipped dispenser's own cooldown: `cooldown: \"pt2h\"`, the one cooldown the "
                        + "monolith read from config rather than from a Java literal");
        assertEquals(StructureService.Outcome.COOLDOWN, structures.press(player, dispenser),
                "so the second press inside those two hours is refused on the cooldown rather than "
                        + "re-running the rule");
    }

    @Test
    void aNonDispenserReachingTheDispenserRuleRefusesRatherThanCasting() {
        GameObjectService catalogue = jellyCatalogue();
        StructureService structures = structuresWith(catalogue);
        DispenserStructureService rule =
                new DispenserStructureService(rewardService(catalogue), catalogue);
        structures.register(StructureType.DISPENSER, rule);

        Structure impostor = new Structure(StructureType.DISPENSER, "hand-built", "somewhere", 60_000L);

        assertEquals(StructureService.Outcome.RULE_NOT_PORTED,
                structures.press(player(), impostor),
                "the cast is guarded, so a hand-built Structure of the right type logs a warning "
                        + "instead of throwing ClassCastException out of a right-click callback");
    }

    // ------------------------------------------------------------------ the translation

    @Test
    void toRewardsProducesOneGameObjectRewardPerEntryInConfigOrder() {
        DispenserStructure dispenser = (DispenserStructure) dispenser(ordered(
                "royal-jelly", 2L, "star-jelly", 1L, "sunflower-seed", 40L));

        List<GameObjectReward> rewards = dispenser.toRewards();

        assertEquals(List.of("royal-jelly", "star-jelly", "sunflower-seed"),
                rewards.stream().map(GameObjectReward::getName).toList(),
                "one row per entry, in the order the config declared them - a HashMap here would "
                        + "make the log line and any future description nondeterministic");
        assertEquals(List.of(2.0, 1.0, 40.0),
                rewards.stream().map(reward -> reward.getQuantity().toDouble()).toList(),
                "the amount is the quantity: the monolith's min == max == amount and "
                        + "probability == 1 collapsed onto the platform's single quantity field");
        for (GameObjectReward reward : rewards) {
            assertEquals(reward.getName(), reward.getId(),
                    "Reward.getId() is unread on this path (only the battlepass's one-time "
                            + "tracking reads it) but is set anyway, because the item name IS this "
                            + "row's identity and a null there is a latent trap");
        }
    }

    @Test
    void theItemTableIsCopiedSoAReloadCannotMutateAPressInFlight() {
        Map<String, Long> live = new LinkedHashMap<>();
        live.put("royal-jelly", 1L);
        DispenserStructure dispenser =
                new DispenserStructure(StructureType.DISPENSER, "d", "p", 60_000L, live);

        live.put("star-jelly", 99L);

        assertEquals(Map.of("royal-jelly", 1L), dispenser.getItems(),
                "the structure took a copy, so a /sim reload rebinding the config cannot change "
                        + "what a placed NPC hands out underneath a press");
        assertThrows(UnsupportedOperationException.class, () -> dispenser.getItems().put("x", 1L),
                "and the copy is unmodifiable, so a caller cannot do the same");
    }

    // ------------------------------------------------------------------ no second path

    /**
     * The seventeen classes this slice deliberately did not port, asserted absent.
     *
     * <p>Not a naming preference: each is superseded by something in the platform, and a second copy
     * would be a second payout path that nothing reconciles with the first. {@code RewardService} is
     * the sharpest — a second one built here would have no handlers registered, and
     * {@code RewardService.reward} throws {@code IllegalStateException("No RewardHandler was found
     * for %s and %s")} for a row it cannot dispatch, from inside a Bukkit right-click callback.
     *
     * <p>The two {@code binder} classes are in the list because they are the pair the brief asked
     * about: a Spring Boot {@code AbstractBindHandler} and a
     * {@code ConfigurationPropertiesBindHandlerAdvisor}, whose entire mechanism is Spring's
     * {@code @ConfigurationProperties} binder. This project has no Spring and no configuration-
     * properties binder to advise, so there is nothing to port them onto — see the slice report.
     */
    @Test
    void thisRepositoryShipsNoSecondRewardSubsystem() {
        List<String> absent = List.of(
                "dev/matswuuu/simulator/beeswarm/reward/RewardService.java",
                "dev/matswuuu/simulator/beeswarm/reward/RewardMixin.java",
                "dev/matswuuu/simulator/beeswarm/reward/binder/RewardBindHandler.java",
                "dev/matswuuu/simulator/beeswarm/reward/binder/RewardHandlerAdvisor.java",
                "dev/matswuuu/simulator/beeswarm/reward/handler/RewardHandler.java",
                "dev/matswuuu/simulator/beeswarm/reward/handler/ItemRewardHandler.java",
                "dev/matswuuu/simulator/beeswarm/reward/handler/StatRewardHandler.java",
                "dev/matswuuu/simulator/beeswarm/reward/handler/HoneyRewardHandler.java",
                "dev/matswuuu/simulator/beeswarm/reward/handler/BattlePointRewardHandler.java",
                "dev/matswuuu/simulator/beeswarm/reward/handler/AmuletRewardHandler.java",
                "dev/matswuuu/simulator/beeswarm/reward/handler/ItemModifierRewardHandler.java",
                "dev/matswuuu/simulator/beeswarm/data/reward/AbstractReward.java",
                "dev/matswuuu/simulator/beeswarm/data/reward/Reward.java",
                "dev/matswuuu/simulator/beeswarm/data/reward/RewardType.java",
                "dev/matswuuu/simulator/beeswarm/data/reward/GivenReward.java",
                "dev/matswuuu/simulator/beeswarm/data/reward/P13nReward.java",
                "dev/matswuuu/simulator/beeswarm/data/reward/ItemModifierReward.java",
                "dev/matswuuu/simulator/beeswarm/payload/reward/OpenRewardMenuPayload.java",
                "dev/matswuuu/simulator/beeswarm/payload/reward/OpenPossibleRewardMenuPayload.java");

        for (String path : absent) {
            assertFalse(Files.exists(mainSources().resolve(path)),
                    path + " is one of the monolith's reward classes and is deliberately not ported: "
                            + "the platform's dev.matswuuu.simulator.reward owns that job");
        }
    }

    /**
     * The Jackson mixin is the platform's, and this repository registers no second one.
     *
     * <p>The monolith's {@code RewardMixin} was a Spring Boot {@code @JsonMixin} carrying
     * {@code @JsonTypeInfo(use = NAME, property = "clazz")} and three subtypes
     * ({@code default}/{@code p13n}/{@code item-modifier}). Jackson 3's annotations live in
     * {@code com.fasterxml.jackson.annotation}, which {@code AGENTS.md} permits for annotations —
     * but the mixin is redundant either way, because
     * {@code dev.matswuuu.simulator.reward.RewardMixin} already exists in the platform, already
     * carries {@code @JsonTypeInfo(use = NAME, property = "type")} with {@code stat} and
     * {@code game-object}, and is already registered by the platform's own {@code ObjectMapperModule}.
     *
     * <p>So the plugin entry point must not mention a reward mixin at all: a second
     * {@code addMixIn(config.Reward.class, …)} would replace the platform's, and the three shipped
     * {@code type: stat} / {@code type: game-object} rows in {@code battlePass.yml} would stop
     * resolving at boot. And {@code ConfigResourcesTest}'s mirror must keep carrying the platform's,
     * or the gate would bind prefixes the server does not — which is the drift that mirror exists to
     * prevent, and it already had to be fixed once for this very mixin.
     */
    @Test
    void theJacksonMixinIsThePlatformsAndThisRepositoryRegistersNoSecondOne() throws IOException {
        String entry = read("dev/matswuuu/simulator/beeswarm/BeeSwarmSimulatorPlugin.java");

        assertFalse(entry.contains("RewardMixin"),
                "the plugin mapper must not add a reward mixin: the platform's ObjectMapperModule "
                        + "already registers dev.matswuuu.simulator.reward.RewardMixin, and adding a "
                        + "second for the same target would REPLACE it and stop every `type: stat` "
                        + "and `type: game-object` reward in battlePass.yml, quest.yml and "
                        + "rebirth.yml from resolving at boot");
        assertFalse(entry.contains("reward.config.Reward"),
                "same reason, stated on the class rather than the mixin: nothing in the plugin entry "
                        + "point may name the platform's reward base type");

        String mirror = Files.readString(testSources().resolve(
                "dev/matswuuu/simulator/beeswarm/config/ConfigResourcesTest.java"));
        assertTrue(mirror.contains("dev.matswuuu.simulator.reward.RewardMixin"),
                "the gate's mirror is the one mapper the test suite binds through, so it has to keep "
                        + "carrying the platform's mixin or a prefix that binds on the server would "
                        + "fail here");
    }

    // ------------------------------------------------------------------ fixtures

    /**
     * The platform's reward service with the platform's own handler on it, built exactly the way
     * {@code SimulatorModule.preInit()} builds it (offset 1405 and 1419 in the resolved jar's
     * bytecode). Nothing here is a stub: a {@link RewardService} with no handler would throw
     * {@code IllegalStateException} on the first row, which is exactly the failure this wiring
     * exists to rule out.
     */
    private static RewardService rewardService(GameObjectService catalogue) {
        RewardService rewardService = new RewardService();
        rewardService.registerHandler(
                new GameObjectRewardHandler(catalogue, new BeeSwarmPlayerService(null, null)));
        return rewardService;
    }

    /**
     * Both catalogues the shipped table can name, and their factories — a real
     * {@link GameObjectService}.
     *
     * <p>{@code item.base.other} is here because the shipped dispenser's {@code ant-pass} resolves
     * through it, and {@code BssShopTest}'s {@code everyNotRegisteredProductReallyIsUnbuildable} would
     * fail for {@code ant-pass} if the service there did not carry it either. {@code jelly.yml} stays
     * because {@code royal-jelly} is the resolvable half of the whole-table refusal.
     */
    private static GameObjectService catalogue() {
        GameObjectService catalogue = jellyCatalogue();
        catalogue.registerConfig(BssTestConfigs.otherItemConfig());
        catalogue.registerFactory(new BssOtherItemFactory());
        return catalogue;
    }

    /** The shipped {@code jelly.yml} catalogue and its factory — a real {@code GameObjectService}. */
    private static GameObjectService jellyCatalogue() {
        GameObjectService catalogue = new GameObjectService();
        catalogue.registerConfig(BssTestConfigs.jellyConfig());
        catalogue.registerFactory(new JellyItemFactory());
        return catalogue;
    }

    private static StructureService structuresWith(GameObjectService catalogue) {
        return new StructureService(Map.of("ant-pass-dispenser", shippedDispenser()), () -> 0L);
    }

    private static DispenserStructure shippedDispenser() {
        return new DispenserStructure(StructureType.DISPENSER, "ant-pass-dispenser", "ant-pass-disp",
                7_200_000L, Map.of("ant-pass", 1L));
    }

    private static Structure dispenser(Map<String, Long> items) {
        return new DispenserStructure(StructureType.DISPENSER, "d", "p", 60_000L, items);
    }

    private static BeeSwarmPlayer player() {
        return BssTestConfigs.withInventoryLimits(new BeeSwarmPlayer(UUID.randomUUID()));
    }

    private static Map<String, Long> ordered(String firstName, long first, String secondName,
                                             long second) {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put(firstName, first);
        map.put(secondName, second);
        return map;
    }

    /** Three entries in a declared order, which {@link #ordered} cannot express. */
    private static Map<String, Long> ordered(String firstName, long first, String secondName,
                                             long second, String thirdName, long third) {
        Map<String, Long> map = ordered(firstName, first, secondName, second);
        map.put(thirdName, third);
        return map;
    }

    private static Path mainSources() {
        // module-relative rather than cwd-relative: the tests are run from :plugin, and every other
        // source-reading test in this repository resolves the same way.
        return Path.of("src", "main", "java");
    }

    private static Path testSources() {
        return Path.of("src", "test", "java");
    }

    private static String read(String relative) {
        try {
            return Files.readString(mainSources().resolve(relative));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}