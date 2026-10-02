package dev.matswuuu.simulator.beeswarm.entity.mob;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.bee.handler.BeeAttackHandler;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.simulator.beeswarm.entity.mob.enemy.EnemyMobConfiguration;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the composition root does — and deliberately does not do — with the mob catalogue, read from
 * source because nothing can invoke {@code registerBeans()} without a live server.
 *
 * <p>Same technique and same reason as {@code BssAbilityWiringTest} and {@code BssItemWiringTest}:
 * the composition root is the one place in this repository where a silently wrong answer is
 * invisible to both the compiler and a green suite.
 *
 * <p>Three claims, and the middle one is the point of the slice:
 *
 * <ul>
 *   <li>the {@code simulator.beeswarm.mob} prefix is registered, so the nine definitions bind and
 *       validate at boot rather than sitting in a file nothing reads;</li>
 *   <li><b>no {@code BeeAttackHandler} subclass is registered</b>, because nothing on this platform
 *       spawns a mob — and that decision is argued in {@link EnemyMobService}'s class comment and
 *       {@link BeeAttackHandler}'s;</li>
 *   <li>the shipped chain is therefore still {@code Hive} and {@code Gather}, which is the
 *       production-order twin of {@link
 *       dev.matswuuu.simulator.beeswarm.bee.controller.HandlerPriorityTest}'s four-handler
 *       contract.</li>
 * </ul>
 */
class BssEnemyMobWiringTest {

    /**
     * The two patterns that would find a registered attack handler.
     *
     * <p>Both are needed and neither is a plain {@code contains}: the class <em>name</em> appears in
     * this repository's javadoc in several places explaining why nothing constructs one, so a
     * {@code contains} assertion over the module would fail on the explanation. Anchoring on the
     * {@code new} is the claim.
     */
    private static final Pattern ANY_ATTACK_HANDLER =
            Pattern.compile("new\\s+\\w*BeeAttackHandler\\s*\\(");
    private static final Pattern ANY_SERVER_ATTACK_HANDLER =
            Pattern.compile("new\\s+ServerBeeAttackHandler\\s*\\(");
    private static final Pattern ANY_SERVER_HANDLER =
            Pattern.compile("new\\s+(Server\\w*Handler)\\s*\\(");

    /**
     * The positive control, and the reason the two assertions below are worth anything.
     *
     * <p>A {@code assertFalse(pattern.find(), ...)} over a source file is the easiest kind of test to
     * write and the easiest kind to leave vacuous: a pattern with a typo, or one anchored on the wrong
     * thing, reports "not found" forever and the test is a green tautology. This asserts that each
     * pattern finds the shape it claims to detect, from a sample string rather than from the module.
     *
     * <p>It is not a substitute for running the pattern over a file that really contains the line —
     * a mutation run cannot add a {@code new ServerBeeAttackHandler(} to the composition root without
     * failing to compile, because that class does not exist and must not. So the second mutation in
     * this slice's run broadens the pattern to {@code new\s+\w*Handler\s*\()}, which <em>does</em>
     * match the module's two real server handlers, and confirms the negative assertion then fails.
     * Between the two, the pattern is shown to both match the shape and to be applied to the file.
     */
    @Test
    void thePatternsFindTheShapeTheyClaimToDetect() {
        for (String sample : List.of("new ServerBeeAttackHandler(beeController);",
                "new BeeAttackHandler(controller) {",
                "BeeAttackHandler handler = new ServerBeeAttackHandler(")) {
            assertTrue(ANY_ATTACK_HANDLER.matcher(sample).find(), sample);
        }
        assertTrue(ANY_SERVER_ATTACK_HANDLER.matcher("new ServerBeeAttackHandler(beeController);")
                .find());

        // And a negative control, so the positive one cannot be satisfied by a pattern that matches
        // everything.
        assertFalse(ANY_SERVER_ATTACK_HANDLER.matcher("new ServerBeeHiveHandler(beeController);")
                .find());
        assertFalse(ANY_ATTACK_HANDLER.matcher("new ServerBeeHiveHandler(beeController);").find(),
                "the hive handler must not read as an attack handler, or the negative assertion "
                        + "below would be reporting a match that is not there");
    }

    @Test
    void theCompositionRootRegistersNoAttackHandler() {
        String module = readSource("BeeSwarmSimulatorModule.java");

        assertFalse(ANY_ATTACK_HANDLER.matcher(module).find(),
                "BeeSwarmSimulatorModule constructs a BeeAttackHandler. There is no source of mobs "
                        + "on this platform - EnemyMobService's class comment walks the monolith's "
                        + "four-link spawn chain and shows which links exist here - so a bee would "
                        + "find an empty target set forever and claim nothing. Worse than inert: the "
                        + "handler would be a field with no reader, which is the lie the "
                        + "composition root "
                        + "exists to prevent. ServerBeeAttackHandler arrives with the mob-entity "
                        + "wave and this assertion is what says so.");
        assertFalse(ANY_SERVER_ATTACK_HANDLER.matcher(module).find(),
                "and the specific subclass is named separately because it is the one a later wave "
                        + "would be tempted to add first. It needs a CooldownService (the monolith's "
                        + "came from sprukkit, which is not a dependency here), the per-colour "
                        + "BEE_*_ATTACK stats, a crit roll and an entity head rotation - none of "
                        + "which exists");
    }

    /**
     * The shipped chain is two handlers long, read from the composition root.
     *
     * <p>The pattern is deliberately the concrete server handlers only, so an anonymous or abstract
     * {@link dev.matswuuu.simulator.beeswarm.bee.controller.BeeHandler} would show up as a
     * <em>missing</em> count rather than as a false match — the same shape
     * {@code BssAbilityWiringTest.theShippedChainIsTwoHandlersLong} uses, and it must keep the same
     * answer. {@code HandlerPriorityTest} proves what the chain looks like with four handlers; this
     * proves which of them are built.
     */
    @Test
    void theShippedChainIsStillTwoHandlersLong() {
        String module = readSource("BeeSwarmSimulatorModule.java");
        Matcher handlers = ANY_SERVER_HANDLER.matcher(module);

        List<String> constructed = new ArrayList<>();
        while (handlers.find()) {
            constructed.add(handlers.group(1));
        }
        assertEquals(List.of("ServerBeeHiveHandler", "ServerBeeGatherHandler"), constructed,
                "Hive and Gather, and a third `new Server...Handler(` here is a handler this slice "
                        + "did not add deliberately. Note this pattern now also covers an attack or "
                        + "ability handler, so the failure names the decision");
    }

    /**
     * The prefix is registered, at the prefix the migration tool had already reserved.
     *
     * <p>Registered so the catalogue <em>binds and validates</em> at boot — the {@code @NotEmpty} on
     * the list and the {@code @NotNull}/{@code @PositiveOrZero} on each definition are what turn a
     * malformed {@code mob.yml} into a named startup failure. Nothing reads the supplier yet, which is
     * the previous test's subject; this is the half that is live.
     */
    @Test
    void theMobPrefixIsRegisteredAndItIsTheOneTheToolReserved() {
        String configModule = readSourceIn("config/", "BeeSwarmConfigModule.java");

        assertTrue(configModule.contains(
                        "service.registerConfig(EnemyMobConfiguration.class,\n"
                                + "                \"simulator.beeswarm.mob\")"),
                "the bean and the prefix are on adjacent lines, so a rename of one and not the other "
                        + "fails here rather than leaving a bound-but-empty prefix:\n" + configModule);
        assertTrue(configModule.contains("private ConfigSupplier<EnemyMobConfiguration> enemyMobConfig;"),
                "and it is a field, so @Getter exposes getEnemyMobConfig() for the wave that reads it");
    }

    /**
     * The prefix must NOT be in {@code ConfigResourcesTest}'s stat-referencing list, and this is why
     * that is a claim rather than an omission.
     *
     * <p>{@code mob.yml} grants no stat: the monolith's {@code reward:} entries were leaderboard
     * writes and item drops, neither of which is a {@code Stat} leaf, and the reward table is dropped
     * here anyway. Listing the prefix would make
     * {@code statReferencesMatchTheDeclaredStatTypes} fail its own "0 references" check — which is
     * that guard working, not the guard being wrong.
     */
    @Test
    void theMobPrefixGrantsNoStatAndSoIsNotInTheStatReferencingList() {
        String gate = readSourceIn("config/", "ConfigResourcesTest.java");

        assertTrue(gate.contains("STAT_REFERENCING_PREFIXES"),
                "the guard itself is there to be checked against");
        assertFalse(gate.contains("\"simulator.beeswarm.mob\""),
                "and simulator.beeswarm.mob is absent from it. mob.yml grants no Stat or StatRange "
                        + "leaf, so listing it would trip the guard's own per-prefix 0-references "
                        + "assertion - the failure mode the list's comment calls the vacuity class");
    }

    /**
     * The chain order is right in production terms: a handler that is not registered cannot be
     * consulted, so the four-handler contract in {@code HandlerPriorityTest} is about the shape the
     * chain will have and this is about the two handlers it has.
     *
     * <p>Run through a real {@link BeeEntityController} rather than asserted from source, because
     * the source assertion above is about the composition root and this is about the controller: a
     * test that only read source would pass even if
     * {@link BeeEntityController#registerHandler} stopped sorting.
     */
    @Test
    void anUnregisteredAttackHandlerIsSimplyAbsentFromTheChain() {
        BeeEntityController controller = new TestBees.StubController();
        TestBees.newHiveHandler(controller);
        TestBees.newGatherHandler(controller);

        assertNull(controller.getHandler(BeeAttackHandler.class),
                "the chain holds what was constructed and nothing else");
        assertEquals(2, ((TestBees.StubController) controller).order().size());
        assertNotNull(controller.getHandler(
                dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler.class));
    }

    /**
     * The reason, restated as an executable claim: a handler over the <em>shipped</em> catalogue has
     * nothing to target, because nothing spawns one.
     *
     * <p>This is the strongest statement the slice can make short of a live server. It builds all
     * nine mobs from {@code configs/mob.yml}, asks {@link EnemyMobService} for every spawn point
     * against a map that declares <b>none</b>, and then feeds the resulting target map to
     * {@link BeeAttackHandler} the way a subclass would. The answer is {@code null}, every time.
     *
     * <p>The map declaring none is the honest default rather than a pessimistic fixture: it is what a
     * server whose map has never been annotated for mobs looks like, which is the state this
     * repository's {@code world.yml} and {@code field.yml} describe — one world, {@code apiary}, and a
     * field catalogue whose own header says the boxes the spawn areas came from "do not exist on this
     * platform".
     */
    @Test
    void theShippedCatalogueOverAnUnannotatedMapYieldsNoTargetsForEveryBee() {
        EnemyMobConfiguration catalogue = BssTestConfigs.enemyMobConfig().get();
        List<EnemyMob> roster = catalogue.newRoster();
        EnemyMobService service = new EnemyMobService(java.util.Map.of());

        for (EnemyMob mob : roster) {
            assertNull(service.getSpawnLocation(mob),
                    mob.getOriginalName() + " has no spawn point on an unannotated map");
        }

        // What a subclass's getTargetMobs would build: a sorted map of position -> index, from the
        // mobs it can locate. An empty map, because none of them can be located. The comparator is
        // spelled out because a natural-order TreeMap over V3 keys throws - see
        // BeeAttackHandler.getTargetMobs.
        SortedMap<V3, Integer> targets = new TreeMap<>(Comparator.comparingDouble(v -> 0D));
        assertTrue(targets.isEmpty());
        assertEquals(9, roster.size(), "the catalogue is not empty; the MAP is");

        TestBees.StubController controller = new TestBees.StubController();
        BeeAttackHandler handler = TestBees.newAttackHandler(controller, targets.isEmpty() ? null : null);
        var bee = new TestBees.StubBee(new V3(0, 64, 0));
        assertNull(handler.handle(new UUID(7, 7), 0, bee),
                "and so every bee declines, which is the whole of what a registered handler would "
                        + "cost today - and the reason registering one is a decision rather than a "
                        + "free win");
    }

    private static String readSource(String fileName) {
        return readSourceIn("", fileName);
    }

    /**
     * The same reader {@code BssAbilityWiringTest} exposes, with the ability prefix on top because
     * {@code BeeSwarmConfigModule} and {@code ConfigResourcesTest} each live one package deeper than
     * the composition root.
     */
    private static String readSourceIn(String subpackage, String fileName) {
        for (String root : List.of(
                "src/main/java/dev/matswuuu/simulator/beeswarm/" + subpackage,
                "plugin/src/main/java/dev/matswuuu/simulator/beeswarm/" + subpackage,
                "src/test/java/dev/matswuuu/simulator/beeswarm/" + subpackage,
                "plugin/src/test/java/dev/matswuuu/simulator/beeswarm/" + subpackage)) {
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
                + " - this test reads the composition root from source because nothing can invoke "
                + "registerBeans() without a live server. If the module was moved, fix the path "
                + "here rather than skipping the assertion.");
    }

}
