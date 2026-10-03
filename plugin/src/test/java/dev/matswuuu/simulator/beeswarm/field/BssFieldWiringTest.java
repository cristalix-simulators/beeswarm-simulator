package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the composition root does with the field service, and what {@link FieldService} does and does
 * not expose after the port was completed.
 *
 * <p>Two claims, and neither can be made by calling anything:
 *
 * <ul>
 *   <li><b>The state-expiry sweep is scheduled</b>, through {@code SafeScheduler} and at the
 *       monolith's one-second period. Nothing can call {@code postInit()} in a test — constructing
 *       {@code BeeSwarmSimulatorModule} needs a {@code ru.cristalix.core.commander.Command} that
 *       only ships in the {@code bukkit-api} versions both this repository and simulator-core
 *       forbid on the test classpath — so the claim is asserted from source and from the constants,
 *       which is the shape every other wiring test in this repository uses.</li>
 *   <li><b>The monolith's dropped methods are now settled</b>: the live ones exist and the dead ones
 *       do not. Reflection, not a source grep, because "this overload does not exist" is precisely
 *       the defect being closed and a substring search would be satisfied by the javadoc that names
 *       it.</li>
 * </ul>
 */
class BssFieldWiringTest {

    // ------------------------------------------------------------------ the schedule

    @Test
    void theStateExpirySweepIsScheduledThroughSafeSchedulerAtTheMonolithsPeriod() {
        String module = moduleSource();

        assertEquals(20L, FieldService.STATE_SWEEP_PERIOD_TICKS,
                "one second, the monolith's @Scheduled(fixedRate = 1, TimeUnit.SECONDS) on "
                        + "FlowerStateUpdateScheduled");
        assertEquals(2, count(module, "FieldService.STATE_SWEEP_PERIOD_TICKS"),
                "as both the delay and the period, the way every other sweep in this file is "
                        + "scheduled - a task with a delay of zero and a period of twenty is a "
                        + "different task from one that repeats every second.\n" + module);
        assertEquals(1, count(module, "FieldService.STATE_SWEEP_TASK_NAME"),
                "and named by its constant, exactly once: a second occurrence would be the same "
                        + "sweep on two independent Bukkit timers, and a missing one is a task "
                        + "SafeScheduler's log lines could not identify.\n" + module);
        assertTrue(module.contains("SafeScheduler.scheduleRepeating(plugin,"),
                "Bukkit permanently cancels a repeating task the first time it throws, with no "
                        + "warning, so this sweep goes through SafeScheduler like the other "
                        + "ten.\n" + module);
        assertTrue(module.contains(".removeExpiredStates(TimeUtil.millis())"),
                "and the clock is passed in rather than read inside the service, because the sweep's "
                        + "signature takes `now` - see FieldService.regrow for why one clock is the "
                        + "whole story.\n" + module);
    }

    @Test
    void thereIsOneFieldServiceAndTheSweepReadsIt() {
        String module = moduleSource();

        assertEquals(1, count(module, "new FieldService("),
                "one field set in the game. Two would mean sixteen discs of flowers that no "
                        + "collector could reach, and one sweep watering only half of them.\n" + module);
        assertTrue(module.contains("this.fieldService = fieldService"),
                "and it is assigned to the field the sweep is scheduled off, rather than a second "
                        + "construction hidden inside postInit().\n" + module);
        assertNotNull(module.indexOf("registerBeans() must run before postInit()"),
                "the sweep's requireNonNull guard is present, so a wiring mistake is a named failure "
                        + "rather than a task that dies on its first tick");
    }

    /**
     * The composition root translates a Bukkit world into the id a {@link FieldPosition} carries,
     * and it does so for <b>both</b> consumers.
     *
     * <p>This is asserted from source because there is no other way to reach it: the two methods
     * that do the translating are private on the composition root and need a live Bukkit
     * {@code Player}, and the seam tests hand their services a {@code PlayerPosition} directly. That
     * gap is not hypothetical — mutating {@code findBukkitPosition} back to
     * {@code location.getWorld().getName()} leaves all 1446 tests green, because the whole
     * translation is invisible to a unit test. So it is pinned here, which is the shape every other
     * wiring claim in this file takes and the reason those claims exist at all.
     *
     * <p>Both needles matter and they fail differently. Dropping the {@code FieldService} one turns
     * every configured field into an unreachable disc; dropping the {@code PlayerPosition} one turns
     * the flame and bubble world guards into refusals that can never match. Both are silent.
     */
    @Test
    void theCompositionRootTranslatesBukkitWorldsIntoTheIdPositionsCarry() {
        String module = moduleSource();

        assertTrue(module.contains("worldService.getWorld(world).map(SimulatorWorld::getId)"),
                "FieldService is handed the Bukkit-world-to-id resolution, so a field declared as "
                        + "`world: 'apiary'` is found by a lookup whose Bukkit world is named "
                        + "something else entirely. Reading getName() here instead is what made "
                        + "getFlowerBlock(Location) answer null for every block of every field.\n"
                        + module);
        assertTrue(module.contains("worldService.getWorld(location.getWorld()).map(SimulatorWorld::getId)"),
                "and findBukkitPosition translates the same way, so a PlayerPosition's world is "
                        + "comparable with the FieldPosition the flame and bubble guards compare it "
                        + "against. Both are Strings and neither throws, so a mismatch here is a "
                        + "guard that silently refuses forever rather than an error.\n" + module);
    }

    // ------------------------------------------------------------------ the port's surface

    /**
     * The five monolith methods that had live callers, by signature.
     *
     * <p>Asserted reflectively because each is the last step of a port whose own note said the
     * flower set was immutable and whose consequence — a flower-tornado ability with no way to lift a
     * flower, a triangulation ability with no way to resolve a triangle — is exactly what a missing
     * method means.
     */
    @Test
    void theLiveMonolithMethodsExist() throws NoSuchMethodException {
        FieldService.class.getDeclaredMethod("addFlowerBlock", FlowerBlock.class);
        FieldService.class.getDeclaredMethod("removeFlowerBlock", FlowerBlock.class);
        FieldService.class.getDeclaredMethod("getFlowerBlocks", Collection.class);
        FieldService.class.getDeclaredMethod("getField", Player.class);
        FieldService.class.getDeclaredMethod("getField", BeeSwarmPlayer.class);
        FieldService.class.getDeclaredMethod("getOpenFields", BeeSwarmPlayer.class);
    }

    /**
     * The two the monolith declared and <b>nothing in the monolith called</b>, and which are therefore
     * named rather than ported.
     *
     * <p>{@code getField(Block)} had two callers inside its own file and none outside it; the
     * {@code isFlower(Location)} overload had none at all, because both real callers
     * ({@code BubbleService}, {@code ToolManager}) pass a {@code Block}. Porting either would add a
     * second way to ask a question this class already answers, with a {@code sprukkit} dependency
     * underneath the {@code Location} one.
     *
     * <p>Asserted as absence rather than as a comment, so a later "let me just add the overload"
     * fails here and has to argue with the count.
     */
    @Test
    void theDeadMonolithOverloadsAreNotPorted() {
        assertEquals(List.of(), methodsNamed("getField", Block.class),
                "getField(Block) is dead in the monolith - getField(Location) and getField(Player) "
                        + "are its only callers, and both are here");
        assertEquals(List.of(), methodsNamed("isFlower", Location.class),
                "isFlower(Location) is dead in the monolith: BubbleService and ToolManager both pass "
                        + "a Block, so the Location overload was never reached");
    }

    /**
     * The one place a colour weight becomes a stat name, and it is uniform across all eight colours.
     *
     * <p>The audit this slice was asked to run. A field's colour weight is a raw {@code Double} and
     * names no stat, so {@code Stat.canMerge}'s {@code getClass()} comparison — the trap that has
     * silently dropped nineteen buffs across four families — cannot apply to it at all. The one stat
     * a colour reaches is {@code <colour>_POLLEN}, read by {@code PollenManager} off
     * {@code flower.getColor()}. So restricting the weights to three colours could only ever
     * <em>shrink</em> that set, and it introduces no mismatch only if the eight are uniform in the
     * first place — which is what this asserts, over all twenty-four composed names rather than over
     * the three that survive.
     */
    @Test
    void everyComposedPollenStatIsDeclaredWithTheSameTypeForEveryColour() throws IOException {
        Map<String, String> declared = declaredStatTypes();

        Map<String, String> pollen = new LinkedHashMap<>();
        Map<String, String> instant = new LinkedHashMap<>();
        Map<String, String> capacity = new LinkedHashMap<>();
        for (PollenColor colour : PollenColor.values()) {
            pollen.put(colour.name(), declared.get(BeeStatNames.pollen(colour)));
            instant.put(colour.name(), declared.get(BeeStatNames.instantConversion(colour)));
            capacity.put(colour.name(), declared.get(BeeStatNames.fieldCapacity(colour)));
        }

        for (Map<String, String> family : List.of(pollen, instant, capacity)) {
            for (Map.Entry<String, String> entry : family.entrySet()) {
                assertNotNull(entry.getValue(), entry.getKey() + " is composed by BeeStatNames and "
                        + "must be declared in stat.yml, or a player touching it throws at runtime");
            }
        }

        assertEquals(1, Set.copyOf(pollen.values()).size(),
                "every <colour>_POLLEN is declared with ONE type across all eight colours, so "
                        + "narrowing the flower colours to three cannot introduce a type that was "
                        + "not already there for the other five: " + pollen);
        assertEquals(1, Set.copyOf(instant.values()).size(),
                "and every INSTANT_<colour>_CONVERSION likewise: " + instant);
        assertEquals(1, Set.copyOf(capacity.values()).size(),
                "and every <colour>_FIELD_CAPACITY likewise: " + capacity);
    }

    // ------------------------------------------------------------------ helpers

    private static final Pattern STAT_ENTRY =
            Pattern.compile("-\\s*type:\\s*(\\S+)\\s*\\n\\s*name:\\s*(\\S+)");

    /**
     * Every {@code name -> type} in the shipped {@code stat.yml}, read from the classpath as text.
     *
     * <p>Text, not a bind, because the claim is about the file's contents and a bind would go through
     * {@code StatConfig}'s own defaults — so a stat missing from the file entirely would be reported
     * by {@code StatRegistry} rather than here, which is a different test with a different job. The
     * pattern requires {@code type} to be the line immediately above {@code name}, which is the
     * shape the file uses; a reorder fails here by name.
     */
    private static Map<String, String> declaredStatTypes() throws IOException {
        try (InputStream in = BssFieldWiringTest.class.getResourceAsStream("/configs/stat.yml")) {
            assertNotNull(in, "configs/stat.yml is on the test classpath");
            String yaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> declared = new LinkedHashMap<>();
            Matcher matcher = STAT_ENTRY.matcher(yaml);
            while (matcher.find()) {
                declared.put(matcher.group(2), matcher.group(1));
            }
            // 40 today: 16 hand-written names plus the 24 composed over the eight PollenColors.
            // The bound is a liveness check on the scan - a regex that stopped matching would
            // report an EMPTY map and every assertion below would pass vacuously.
            assertTrue(declared.size() >= 40, "the scan found only " + declared.size()
                    + " stats, so it is not reading the file it thinks it is: " + declared.keySet());
            return declared;
        }
    }

    private static List<String> methodsNamed(String name, Class<?> parameter) {
        return java.util.Arrays.stream(FieldService.class.getDeclaredMethods())
                .filter(method -> method.getName().equals(name))
                .filter(method -> method.getParameterCount() == 1)
                .filter(method -> method.getParameterTypes()[0].equals(parameter))
                .map(Method::getName).toList();
    }

    private static String moduleSource() {
        for (String root : List.of("", "plugin/")) {
            Path path = Path.of(root, "src/main/java/dev/matswuuu/simulator/beeswarm",
                    "BeeSwarmSimulatorModule.java");
            if (Files.isRegularFile(path)) {
                try {
                    return Files.readString(path);
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot read " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find BeeSwarmSimulatorModule.java under the module "
                + "or the repository root. This test reads the tree from disk because its contents "
                + "are the claim; if the module moved, fix the path here rather than skipping the "
                + "assertion.");
    }

    private static int count(String haystack, String needle) {
        int occurrences = 0;
        int at = haystack.indexOf(needle);
        while (at >= 0) {
            occurrences++;
            at = haystack.indexOf(needle, at + needle.length());
        }
        return occurrences;
    }

}