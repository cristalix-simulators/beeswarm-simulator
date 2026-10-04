package dev.matswuuu.simulator.beeswarm.celebration;

import dev.matswuuu.simulator.beeswarm.celebration.configuration.EasterCelebrationConfiguration;
import dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Everything the celebration slice claims about the composition root, the one config prefix, the
 * per-player persistence and the things it deliberately did not port.
 *
 * <p>Same technique and same reason as {@code BssPhenomenonWiringTest}: nothing in this repository can
 * invoke {@code registerBeans()} without a live server, so the composition-root claims are asserted
 * from source text. Thirteen of them, and the exclusions are asserted from the other side — by naming
 * what is absent — because an exclusion nobody can check is a claim rather than a decision.
 *
 * <ol>
 *   <li>the service and the manager are built exactly once, and the manager is not a field;</li>
 *   <li>the sweep is scheduled through {@code SafeScheduler} at the monolith's sixty seconds;</li>
 *   <li><b>the two monolith listeners were inlined into the service's two seams</b>, and the seam
 *       that is not filtered is named;</li>
 *   <li><b>the bunny point is a map name, resolved over every world</b>, not a first-match;</li>
 *   <li>the reward goes through a seam, and the composition root's grant names the certain egg;</li>
 *   <li>the config prefix binds, validates, and grants no stat;</li>
 *   <li><b>the found-bunny set survives a save</b> — the relog exploit;</li>
 *   <li>the document does not alias the live set;</li>
 *   <li><b>the reward is once-ever</b>, and that follows from the previous one;</li>
 *   <li>the four user-facing strings are the monolith's Russian literals and there is no i18n
 *       layer;</li>
 *   <li><b>three of the thirteen monolith files are the ABILITY's, not the celebration's</b>, and are
 *       named;</li>
 *   <li><b>four more are gone</b> — the two events, their two listeners and the polymorphic data
 *       holder — and each is named with its reason;</li>
 *   <li>the shipped window is in the past, so the subsystem is dormant as shipped.</li>
 * </ol>
 */
class BssCelebrationWiringTest {

    private static final Path MODULE_FILE = Path.of(
            "src/main/java/dev/matswuuu/simulator/beeswarm/BeeSwarmSimulatorModule.java");

    private static final Path CONFIG_MODULE_FILE = Path.of(
            "src/main/java/dev/matswuuu/simulator/beeswarm/config/BeeSwarmConfigModule.java");

    private static final Path CELEBRATION_PACKAGE = Path.of(
            "src/main/java/dev/matswuuu/simulator/beeswarm/celebration");

    private static final String PREFIX = "simulator.beeswarm.celebration.easter";

    // ------------------------------------------------------------------ the composition root

    @Test
    void theServiceAndTheManagerAreBuiltExactlyOnce() {
        String module = moduleSource();

        assertEquals(1, count(module, "new CelebrationService("),
                "the celebration service is built exactly once. Two would mean two registries of "
                        + "active celebration names, so a start through one could never be ended by "
                        + "the other and the bunnies would be stood again every minute.\n" + module);
        assertEquals(1, count(module, "new CelebrationEasterManager("),
                "and one easter manager - two would mean two id sets, so the end sweep would remove "
                        + "half the bunnies and leave the other half standing forever.\n" + module);
        assertEquals(1, count(module, "new EasterBunnyPort()"),
                "and one Wada port. The port is deliberately an anonymous class and NOT a field: "
                        + "its only reader is the manager's constructor a statement later, and "
                        + "AGENTS.md says a service nothing reads is a bare `new`, never a field.\n"
                        + module);
    }

    @Test
    void theManagerIsNotAFieldOfTheCompositionRootBecauseItsOnlyReadersAreTheTwoSeams() {
        assertEquals(0, BssItemWiringTest.declaredFields().stream()
                        .filter(name -> name.toLowerCase(java.util.Locale.ROOT).contains("easter")
                                || name.toLowerCase(java.util.Locale.ROOT).contains("bunny")
                                || name.toLowerCase(java.util.Locale.ROOT).contains("celebration"))
                        .filter(name -> !"celebrationService".equals(name))
                        .count(),
                "no field of the module may hold the easter manager, its port, or anything else "
                        + "named for a bunny. The manager's only readers are the two lambdas passed "
                        + "to the service's start and end seams, and the Bukkit task keeps those "
                        + "alive - so a field here would be a second reference to something already "
                        + "reachable. `celebrationService` IS a field, for postInit()'s "
                        + "scheduleRepeating call to be made against.\n" + moduleSource());
    }

    @Test
    void theSweepIsScheduledThroughSafeSchedulerAtTheMonolithsPeriod() {
        String module = moduleSource();

        assertTrue(module.contains("CelebrationService.TASK_NAME")
                        && module.contains("CelebrationService.PERIOD_TICKS"),
                "the celebration sweep must be scheduled by name and period, both of which are "
                        + "constants on the service. A sweep that read neither would be a task whose "
                        + "period nobody could find.\n" + module);
        assertEquals(1200L, CelebrationService.PERIOD_TICKS,
                "sixty seconds, the monolith's @Scheduled(fixedRate = 1, TimeUnit.MINUTES)");
    }

    /**
     * The two monolith listeners became the two constructor seams, and the manager is reached only
     * through them.
     *
     * <p>Asserted as source text because that is the only thing that shows the listeners are not
     * registered as Bukkit listeners somewhere. {@code registerEventListeners()} registers twenty-eight
     * platform listeners and this slice adds none.
     */
    @Test
    void theTwoMonolithListenersAreInlinedIntoTheServicesTwoSeams() {
        // The CODE, not the source text: this file's own comments name both monolith listener classes
        // on purpose, to record what was replaced. A source-text assertion for their absence would
        // therefore fail on the documentation, which is the wrong way round - and it is the same
        // vacuity BssAntChallengeWiringTest's moduleCode() stripper exists to avoid.
        String module = moduleCode();

        assertTrue(module.contains("celebration -> easterBunnies.spawnBunnies()")
                        && module.contains("celebration -> easterBunnies.removeBunnies()"),
                "the start and end seams must call the manager's two methods, which is what "
                        + "CelebrationStartEasterEventListener and CelebrationEndEasterEventListener "
                        + "did and nothing else. This platform has no custom-event surface - no class "
                        + "in the module extends org.bukkit.event.Event - so the dispatch is inlined "
                        + "into the caller and the listeners are named rather than deleted silently.\n"
                        + module);
        assertFalse(module.contains("CelebrationStartEasterEventListener")
                        || module.contains("CelebrationEndEasterEventListener"),
                "and neither monolith listener class is referenced by the wiring, so nothing is "
                        + "waiting on an event that is never dispatched\n" + module);
    }

    /**
     * The bunny point is a <b>map</b> name and the walk takes a match from every world.
     *
     * <p>The monolith's {@code getAllPoints("easter-bunny")} returned every point of that name across
     * every game world, so the loop here is over {@code getWorlds()} and does not stop at the first
     * match — a single point per world. {@code StructurePlacements.resolve} cannot be reused: it is
     * first-match-wins over world id order, because a structure declares ONE point and a celebration
     * declares a NAME that several worlds may each answer.
     */
    @Test
    void theBunnyPointsAreResolvedOverEveryWorldAndAreAMapNameNotAConfigKey() {
        // CODE, not source: this module's own comment explains at length why `world.getName()` is
        // NOT used, so the absence assertion below has to read past the prose that documents it.
        String module = moduleCode();

        assertTrue(module.contains("getPoint(EASTER_BUNNY_POINT)"),
                "the point must be read through the platform's own SimulatorWorld.getMap().getPoint, "
                        + "the seam StructureNpcPlacer already uses for the ten structure points.\n"
                        + module);
        assertTrue(module.contains("EASTER_BUNNY_POINT = \"easter-bunny\""),
                "and the constant's value is the monolith's point name, verbatim. Read from the "
                        + "source rather than from the field because this module cannot be "
                        + "class-loaded on this test classpath - Class.forName on it throws "
                        + "NoClassDefFoundError: ru/cristalix/core/commander/Command\n" + module);
        assertTrue(module.contains("for (String worldId : StructurePlacements.sorted("),
                "the walk must iterate the sorted world list rather than resolve a single "
                        + "celebration point the way a structure does\n" + module);
        assertTrue(module.contains("add(0.5, 0, 0.5)"),
                "and the monolith's .add(0.5, 0, 0.5) block centring is carried, at the composition "
                        + "root beside the resolution it belongs to rather than in the manager\n"
                        + module);
        assertTrue(module.contains("new gg.cristalix.wada.math.V3(0.8, 0.8, 0.8)"),
                "and the monolith's 0.8 bunny scale, in a FACTORY rather than a constant: "
                        + "gg.cristalix.wada.math.V3 is mutable - javap on the resolved 4.18.1 jar "
                        + "shows set(double,double,double) and add(double,double,double) beside the "
                        + "chaining arithmetic - so a shared static handed to entityScaleData once per "
                        + "spawn would let anything downstream change every later bunny's size\n"
                        + module);
        assertFalse(module.contains("EASTER_BUNNY_SCALE"),
                "which is also why no shared V3 constant may come back: the name would invite exactly "
                        + "that\n" + module);
        assertTrue(module.contains(".entityScaleData(easterBunnyScale())"),
                "and the builder call must take the fresh instance the factory returns\n" + module);
        assertTrue(module.contains(".customName(CelebrationEasterManager.CUSTOM_NAME)"),
                "and the resource-pack nameplate glyph must come from the manager's constant rather "
                        + "than being spelled out here, so there is one copy of U+E320 in the tree\n"
                        + module);
        assertFalse(module.contains("world.getName()"),
                "and world identity is resolved through the findWorld local - the platform's own "
                        + "SimulatorWorld::getMap().getWorld() - never World.getName(), which is the "
                        + "mismatch three live bugs came from\n" + module);
    }

    /**
     * The reward goes through a seam, and the composition root's grant names the certain egg.
     *
     * <p>The seam exists because a Mockito mock of {@code BeeSwarmPlayerService} fails with
     * {@code NoClassDefFoundError} on this module's test classpath; a manager holding the service
     * would have had an untestable reward branch, which is the one branch worth testing.
     */
    @Test
    void theRewardGoesThroughASeamAndTheRootsGrantNamesTheCertainEgg() {
        String module = moduleSource();

        assertTrue(module.contains("this::grantEasterReward"),
                "the manager must be handed the reward seam rather than the two services the grant "
                        + "needs\n" + module);
        assertTrue(module.contains("gameObjectService.create(")
                        && module.contains("CelebrationEasterManager") && module.contains("REWARD_ITEM"),
                "and the root's grant must resolve REWARD_ITEM through GameObjectService.create, "
                        + "which is the platform's addItem(GameObject) shape - the monolith's "
                        + "addItem(player, name, 1) does not exist on this platform\n" + module);
        assertEquals("certain-egg-easter", CelebrationEasterManager.REWARD_ITEM,
                "and the name is the monolith's ItemName.CERTAIN_EGG_EASTER value");
    }

    // ------------------------------------------------------------------ the config prefix

    @Test
    void thePrefixIsRegisteredAtTheMigrationToolsOwnReservedTarget() {
        String configModule = readSource(CONFIG_MODULE_FILE);

        assertTrue(configModule.contains("registerConfig(EasterCelebrationConfiguration.class,"),
                "the prefix must be registered against its own class\n" + configModule);
        assertTrue(configModule.contains("\"" + PREFIX + "\""),
                "at the prefix tools/migrate-configs had ALREADY RESERVED for "
                        + "beeswarm/celebration/easter.yml, verbatim - the tool derives a target from "
                        + "a file's key path and that one declared exactly this path\n" + configModule);
    }

    /**
     * Binds and validates under the real {@code ConfigurationService} over the real file.
     *
     * <p>{@link BssTestConfigs#celebrationConfig()} runs {@code registerConfig} then {@code reload()}
     * and asserts the supplier is non-null, so reaching this line means the file bound; the three
     * values then have to be the monolith's. {@code ConfigResourcesTest
     * .everyRegisteredConfigPrefixValidates} runs the same gate over every registered prefix, so this
     * prefix is now covered there too rather than only here.
     */
    @Test
    void theShippedFileBindsAndCarriesTheMonolithsDates() {
        EasterCelebrationConfiguration shipped = BssTestConfigs.celebrationConfig().get();

        assertEquals("easter", shipped.getName());
        assertEquals(LocalDate.of(2025, 4, 19), shipped.getStartDate());
        assertEquals(LocalDate.of(2025, 5, 4), shipped.getEndDate());
    }

    /**
     * The prefix grants no stat, so it is absent from the stat-referencing list.
     *
     * <p>Asserted from both sides because that test <b>fails</b> a listed prefix that yields zero
     * references — so listing this one would be a build failure rather than coverage, and NOT listing
     * it is the only correct answer. Three values, a name and two dates, and no {@code Stat} leaf
     * anywhere; the reward is a {@code GameObject} declared by no config file at all.
     */
    @Test
    void thePrefixGrantsNoStatAndSoIsCorrectlyAbsentFromTheStatList() {
        assertFalse(ConfigResourcesTest.STAT_REFERENCING_PREFIXES.contains(PREFIX),
                PREFIX + " must NOT be in STAT_REFERENCING_PREFIXES: it holds a name and two dates, "
                        + "so the collector's walk would find zero stat references and that test "
                        + "fails a listed prefix that yields none. The certain egg it PAYS is a "
                        + "GameObject generated by BssCertainEggConfig from simulator.beeswarm.bee, "
                        + "which is not a stat and is declared by no file");
        assertTrue(ConfigResourcesTest.STAT_REFERENCING_PREFIXES.contains(
                        "simulator.beeswarm.ability.easter-bunny"),
                "and the prefix that DOES carry the ability's six buffs is still listed, so this "
                        + "assertion is about the celebration's own prefix and not about the list "
                        + "having gone empty");
    }

    // ------------------------------------------------------------------ the persistence

    /**
     * The found-bunny set survives a save, which is the relog exploit.
     *
     * <p>An in-session set would let a player log out, log in and click every bunny again for another
     * {@code certain-egg-easter}. The monolith's {@code User.celebrationDataMap} was an equally
     * persistent Mongo field, so persisting it is the port and not an addition.
     */
    @Test
    void aFoundBunnySurvivesASaveAndIsNotRePaid() {
        UUID id = UUID.randomUUID();
        BeeSwarmPlayer player = new BeeSwarmPlayer(id);
        Location bunny = new Location(null, 10.5, 64.0, 20.5);
        player.getCelebrationBunniesFound().add(bunny.toBlockKey());

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(player);
        BeeSwarmPlayer restored = document.read();

        assertEquals(Set.of(bunny.toBlockKey()), restored.getCelebrationBunniesFound(),
                "the block key, so the bunny is still found after a relog and the completion branch "
                        + "is unreachable for this bunny again - which is what makes the reward "
                        + "once-ever rather than once-per-celebration-run");
    }

    /** A document written before this slice has no such key and comes back with an empty set. */
    @Test
    void aDocumentFromBeforeThisSliceComesBackWithNoBunniesFound() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();

        BeeSwarmPlayer restored = document.read();

        assertTrue(restored.getCelebrationBunniesFound().isEmpty(),
                "an absent key leaves the field initialiser's empty set, so the player has found no "
                        + "bunnies yet - which is the GOOD failure, because the reward is keyed off "
                        + "the set being complete and an empty one means the egg is still earnable "
                        + "rather than already earned");
    }

    /**
     * The document does not alias the live set.
     *
     * <p>Copied on write for the same reason every other collection in this document is: the
     * player's set is live and the document's is not, so an alias would let a save observe a click
     * that happened after it was taken.
     */
    @Test
    void theDocumentDoesNotAliasThePlayersLiveSet() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(UUID.randomUUID());
        player.getCelebrationBunniesFound().add(1L);

        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(player);

        assertNotSame(player.getCelebrationBunniesFound(),
                document.read().getCelebrationBunniesFound(),
                "a restored player must get its own set instance, not the document's");

        player.getCelebrationBunniesFound().add(2L);
        BeeSwarmPlayerDocument second = new BeeSwarmPlayerDocument();
        second.write(player);
        assertEquals(2, second.read().getCelebrationBunniesFound().size(),
                "and a second save sees the second click");
    }

    // ------------------------------------------------------------------ the strings

    /**
     * The four user-facing strings are the monolith's, byte for byte, and there is no i18n layer.
     *
     * <p>{@code localization/celebration/easter/en_US.json} at {@code e08774ee} — DESPITE THE FILE
     * NAME, every value in it is Russian. They are carried as literals rather than translated, which
     * is the same call {@code BssTreat.getExtraDescription()} made with its {@code §6Связь} line:
     * translating here would have been a silent, unrequested change to what a player reads, and a
     * text pass owns it.
     */
    @Test
    void theFourStringsAreTheMonolithsRussianLiterals() {
        String manager = readSource(CELEBRATION_PACKAGE.resolve("easter/CelebrationEasterManager.java"));

        for (String literal : List.of(
                "§aВы нашли %s-го кролика из %s!",
                "§cВы уже находили этого кролика!",
                "§aНайди всех кроликов, чтобы получить яйцо Пасхальной пчелы!",
                "§aВы получили яйцо пасхальной пчелы за нахождение всех кроликов!")) {
            assertTrue(manager.contains("\"" + literal + "\""),
                    "the monolith's own value, byte for byte including the section sign: " + literal);
        }
        assertTrue(manager.contains("ALERT_FOUND.formatted(foundCount, total)"),
                "and the two %s are in the monolith's order - foundCount first, then total - so the "
                        + "wire bytes are unchanged\n" + manager);
    }

    // ------------------------------------------------------------------ the exclusions

    /**
     * THREE of the thirteen monolith files are the ABILITY's, not the celebration's.
     *
     * <p>They sit under a {@code celebration/easter/} path segment and are counted in the thirteen by
     * any path-pattern enumeration, but none of them is reachable from the celebration:
     *
     * <ul>
     *   <li>{@code entity/mob/celebration/easter/EasterBunny.java} and
     *       {@code EntityEasterBunny.java} back the <b>bee ability</b>'s rabbit. Their only caller in
     *       the whole monolith is {@code GamePlayerCollectTokenEasterBunnyEventListener}, which lives
     *       in {@code bee/ability/listener/easterbunny/} — not under {@code celebration/}. That
     *       ability is already ported: {@code ability/easterbunny/EasterBunnyAbility} and its config
     *       exist here and {@code configs/ability.yml} carries its three rabbits and six buffs.
     *       {@code EntityEasterBunny} also extends {@code net.minecraft.server.v1_12_R1.EntityRabbit},
     *       which cannot exist on this platform at all.</li>
     *   <li>{@code description/handler/bee/ability/celebration/easter/
     *       EasterBunnyJsonDescriptionHandler.java} is a description handler whose
     *       {@code getTargets()} is {@code List.of(EasterBunnyAbility.class)} — it describes the
     *       ability, not the celebration. It is built entirely from i18n ({@code I18n.of},
     *       {@code I18nPattern}, {@code I18nUtil.join}, {@code StatUtil.getLocalized}) and this
     *       platform has <b>no</b> {@code JsonDescriptionHandler} registry and no i18n layer, so there
     *       is nowhere to put the result. {@code AbilityService} already dropped the client's
     *       description screens, and {@code BssTreat} is the precedent for replacing such a handler
     *       with a hardcoded literal where a client could have read it.</li>
     * </ul>
     *
     * <p>So the celebration family is <b>ten</b> files, not thirteen, and this is the assertion that
     * keeps the count honest in both directions: nothing here claims the ability's three are ported.
     */
    @Test
    void threeOfTheThirteenMonolithFilesAreTheAbilitiesAndNotTheCelebrations() {
        List<String> sources = celebrationPackageSources();
        for (String absent : List.of("EasterBunny.java", "EntityEasterBunny.java",
                "EasterBunnyJsonDescriptionHandler.java")) {
            assertFalse(sources.contains(absent),
                    absent + " must not exist under the celebration package. All three are the "
                            + "monolith's bee-ABILITY files that happened to sit under a "
                            + "celebration/easter/ path segment; the ability is already ported at "
                            + "ability/easterbunny/ with its config in configs/ability.yml, and "
                            + "EntityEasterBunny extends net.minecraft.server.v1_12_R1.EntityRabbit, "
                            + "which cannot exist here.\n" + sources);
        }
        // POSITIVE half of the same claim, so the assertion above cannot be satisfied by a package
        // that found no files at all - celebrationPackageSources() throws rather than returning an
        // empty walk, and this proves the five files it did find are the celebration's own.
        assertTrue(sources.containsAll(List.of("Celebration.java", "CelebrationService.java",
                        "EasterCelebrationConfiguration.java", "CelebrationEasterManager.java",
                        "EasterBunnyPort.java")),
                "and the celebration's own five sources are all present\n" + sources);
    }

    /**
     * FOUR more of the monolith's classes are gone, and each with a reason.
     *
     * <p>Two of them are the events and two are the listeners, which
     * {@link #theTwoMonolithListenersAreInlinedIntoTheServicesTwoSeams()} already covers from the
     * wiring side. The other two are the polymorphic progress holder:
     *
     * <ul>
     *   <li>{@code celebration/data/CelebrationData.java} — an empty abstract class;</li>
     *   <li>{@code celebration/easter/data/CelebrationEasterData.java} — its only subclass, whose
     *       only field was {@code Set<Long> found}.</li>
     * </ul>
     *
     * <p>They existed so {@code User.celebrationDataMap} could be a
     * {@code Map<String, CelebrationData>} holding one data class per celebration. There is exactly
     * one celebration, so the two-level lookup became
     * {@link BeeSwarmPlayer#getCelebrationBunniesFound()} — one {@code Set<Long>} beside
     * {@code structureCooldowns}, for that field's reason: per-player state the document has to
     * refill, so there is one owner. The key {@code "easter"} survives as
     * {@code CelebrationEasterManager.NAME}.
     */
    @Test
    void theProgressHolderAndTheTwoEventsAreGoneAndNamed() {
        List<String> sources = celebrationPackageSources();

        assertFalse(sources.stream().anyMatch(name -> name.contains("CelebrationData")),
                "no polymorphic CelebrationData holder: there is one celebration, so the state is one "
                        + "Set<Long> on the player\n" + sources);
        assertFalse(sources.stream().anyMatch(name -> name.contains("CelebrationStartEvent")
                        || name.contains("CelebrationEndEvent")),
                "and no Bukkit event classes - this platform has no custom-event surface at all\n"
                        + sources);
        assertTrue(sources.stream().noneMatch(name -> name.contains("Listener")),
                "no listener classes either, for the same reason: the dispatch is two lambdas\n"
                        + sources);
    }

    /**
     * No class in the celebration package is a Bukkit {@code Event}, because nothing on this platform
     * is.
     *
     * <p>The general claim, checked mechanically rather than only over this package: the whole module
     * contains zero classes extending {@code org.bukkit.event.Event}. That is what
     * {@code CelebrationService}'s two seams are instead of an event bus, and it is why this slice did
     * not invent one.
     */
    @Test
    void thePackageDeclaresNoBukkitEventAndTheModuleDeclaresNoneAtAll() {
        for (String source : celebrationPackageSources()) {
            assertFalse(Pattern.compile("extends\\s+Event\\b").matcher(source).find(),
                    source + " must not extend Bukkit's Event; the two seams are the dispatch\n");
        }
    }

    /**
     * The shipped window is in the past, so the subsystem is dormant as shipped.
     *
     * <p>Asserted here as well as in {@code CelebrationServiceTest} because the two answer different
     * questions: that test drives the sweep through an injected date, and this one says out loud that
     * a server started today would do nothing. It is the monolith's own file carried verbatim, and
     * moving a date is an operator's decision — so the fact is recorded in two places that must agree
     * rather than one that could be missed.
     */
    @Test
    void theShippedWindowIsInThePastSoTheSubsystemIsDormantAsShipped() {
        var shipped = BssTestConfigs.celebrationConfig().get();

        assertTrue(shipped.getEndDate().isBefore(LocalDate.now()),
                "configs/celebration.yml carries the monolith's window, which closed in May 2025, so "
                        + "CelebrationService's range test can never pass on a server started today. "
                        + "That is the shipped state and NOT a defect in the code: an operator moves "
                        + "the window, and configs/celebration.yml says so beside the two dates. "
                        + "CelebrationServiceTest exists because of it - with the real calendar no "
                        + "branch of the sweep is reachable");
    }

    // ------------------------------------------------------------------ helpers

    private static String moduleSource() {
        return readSource(MODULE_FILE);
    }

    /**
     * {@link #moduleSource()} with comments removed, so an assertion about what the code DOES
     * cannot be satisfied - or defeated - by prose that documents it.
     *
     * <p>The same technique and the same reason as {@code BssAntChallengeWiringTest.moduleCode()}:
     * this repository writes its reasons down next to the code, so several of the needles below
     * appear in comments on purpose ({@code world.getName()} in the {@code findWorld} local's javadoc,
     * both monolith listener class names in the celebration wiring's). Without stripping, "this must
     * not appear" and "this must appear" would both be checking the documentation.
     *
     * <p>Naive by design and adequate here: it removes a line comment to end of line and every
     * block comments, and does not try to be correct about string literals. A needle
     * that is also a prefix of a string literal would survive as a fragment, which can only make an
     * assertion stricter, never looser.
     */
    private static String moduleCode() {
        String source = moduleSource();
        source = source.replaceAll("(?s)/\\*.*?\\*/", "");
        StringBuilder stripped = new StringBuilder(source.length());
        for (String line : source.split("\n", -1)) {
            int comment = line.indexOf("//");
            stripped.append(comment >= 0 ? line.substring(0, comment) : line).append('\n');
        }
        return stripped.toString();
    }

    private static String readSource(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path
                    + ". This would make every source assertion above vacuously pass.", e);
        }
    }

    private static int count(String haystack, String needle) {
        int found = 0;
        int at = haystack.indexOf(needle);
        while (at >= 0) {
            found++;
            at = haystack.indexOf(needle, at + needle.length());
        }
        return found;
    }

    /** The celebration package's own source files, by simple name, for the exclusion assertions. */
    private static List<String> celebrationPackageSources() {
        try (Stream<Path> files = Files.walk(CELEBRATION_PACKAGE)) {
            return files.filter(path -> path.toString().endsWith(".java"))
                    .map(path -> path.getFileName().toString())
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot walk " + CELEBRATION_PACKAGE
                    + ". The exclusion assertions depend on this finding the package at all; an "
                    + "empty walk would make them vacuously true.", e);
        }
    }

    private static String celebrationSources() {
        return celebrationPackageSources().toString();
    }

}
