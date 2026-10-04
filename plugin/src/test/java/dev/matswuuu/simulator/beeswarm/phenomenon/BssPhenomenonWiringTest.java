package dev.matswuuu.simulator.beeswarm.phenomenon;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.DraughtPhenomenon;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.PhenomenonConfiguration;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.RainPhenomenon;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.SnowPhenomenon;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Everything the phenomenon slice claims about the composition root, the four config prefixes, the
 * frozen channel list and the things it deliberately did not port — asserted from source and from
 * bound config, because nothing in this repository can invoke {@code registerBeans()} without a live
 * server.
 *
 * <p>Same technique and same reason as {@code BssFlameWiringTest},
 * {@code BssTokenWiringTest} and {@code BssStructureWiringTest}. Ten claims:
 *
 * <ol>
 *   <li>the service is built exactly once, scheduled through {@code SafeScheduler} at the monolith's
 *       five-second period, and is not handed out by the composition root;</li>
 *   <li><b>the service and its two handlers share one clock</b> — the one thing that makes an
 *       injected deadline comparable at all;</li>
 *   <li>the two handlers really do take the flame and the bubble, which is the point of the slice;</li>
 *   <li><b>no channel was added</b> — {@code BssChannel} is frozen and already carried both;</li>
 *   <li><b>neither payload class exists and nothing sends</b>;</li>
 *   <li>the four config prefixes bind and their numbers are the monolith's;</li>
 *   <li><b>exactly two of the four configured ids have a handler</b>, and the two that do not are
 *       named with the link each one is waiting on;</li>
 *   <li><b>no command was ported</b>, and the platform's command concept is named so the omission is
 *       a decision rather than an oversight;</li>
 *   <li>no client code and no Bukkit chunk listener arrived in the package;</li>
 *   <li>the announcement is vanilla chat, not a Wada notification.</li>
 * </ol>
 */
class BssPhenomenonWiringTest {

    // ------------------------------------------------------------------ the composition root

    @Test
    void theServiceIsBuiltExactlyOnce() {
        String module = moduleSource();

        assertEquals(1, count(module, "new PhenomenonService("),
                "the phenomenon service is built exactly once. Two would mean two registries, so a "
                        + "phenomenon started through one could never be expired by the other and "
                        + "the sweep would double every multiplier.\n" + module);
        assertEquals(1, count(module, "new DraughtPhenomenonHandler("),
                "and one draught handler - two would mean two deadline fields and one of them "
                        + "would never be read.\n" + module);
        assertEquals(1, count(module, "new RainPhenomenonHandler("), "and one rain handler.\n" + module);
    }

    @Test
    void theServiceIsNotAFieldOfTheCompositionRootBecauseItsOnlyReaderIsTheSweep() {
        // A LIST OF FIELD DECLARATIONS read from the module's own source, not a substring of a `new`
        // statement, so it sees a phenomenon service under any field name or type rather than only
        // the one this file happens to spell.
        //
        // The phenomenon service IS a field of the module - postInit() schedules its sweep off it -
        // so neither "no field of this name" nor "no field among the three the bundle hands out" is
        // the claim, and the second would be vacuous anyway because `handedOutServices()` is filtered
        // to three types and could never contain this one under any edit. The claim that is neither
        // is the one this file can make: the player initializer, the only class holding a
        // reference to the module, does not read the field.
        assertEquals(0, BssItemWiringTest.initializerReadsOf("phenomenonService"),
                "the player initializer reads the phenomenonService field. Its readers are "
                        + "the sweep scheduled in postInit() and the gather-time consumers of the two "
                        + "multipliers it writes, neither of which goes through the player "
                        + "initializer - so a reader there would be the lie the bundle exists to "
                        + "prevent:\n" + moduleSource());
    }

    @Test
    void theSweepIsScheduledThroughSafeSchedulerAtTheMonolithsPeriod() {
        String module = moduleSource();

        assertTrue(module.contains("PhenomenonService.TASK_NAME")
                        && module.contains("PhenomenonService.PERIOD_TICKS"),
                "the phenomenon sweep must be scheduled by name and period, both of which are "
                        + "constants on the service. A sweep that read neither would be a task whose "
                        + "period nobody could find.\n" + module);
        assertEquals(100L, PhenomenonService.PERIOD_TICKS,
                "five seconds, the monolith's @Scheduled(fixedRate = 5, TimeUnit.SECONDS)");
        // The count grew from four to nine while this class did not: slice 38 added the flame and
        // the bubble sweeps and slice 40 added the walking-passive one, the field unfreeze added the
        // flower-state expiry sweep, the sprout slice added the sprout sweep, and the
        // ant-challenge slice added the ninth - its own AntChallengeInfoUpdateScheduled. The
        // celebration slice added the TENTH.
        //
        // BssFlameWiringTest owns the STRONGER form of this claim - it names all ten TASK_NAME
        // constants, requires each to appear exactly once, and additionally requires that every
        // scheduled sweep passes a TASK_NAME constant, where this one only counts the schedule
        // calls - so this is the cheap half and it is not the one to strengthen. Its count and this
        // one are the same number by construction, so they cannot drift apart without both failing.
        assertEquals(10, count(module, "SafeScheduler.scheduleRepeating("),
                "ten sweeps: the effect expiry and the sprinkler from earlier slices, the flame "
                        + "the bubble from slice 38, the phenomenon sweep from slice 39, the "
                        + "walking-passive sweep from slice 40, the flower-state expiry sweep "
                        + "from the field unfreeze, the sprout sweep from the sprout slice, the "
                        + "ant challenge sweep from the ant-challenge slice and the celebration "
                        + "sweep from the celebration slice. "
                        + "An eleventh would be a sweep this test has never "
                        + "heard of, and one of these scheduled twice would run every phenomenon "
                        + "twice per period.\n" + module);
    }

    /**
     * The service and both handlers are handed <b>the same</b> {@code System::currentTimeMillis}.
     *
     * <p>Not tidiness. The service compares a deadline the handler wrote against its own clock, so
     * two clocks disagreeing by a millisecond would expire a phenomenon a millisecond early or late
     * — and with the injected-clock design this slice introduces, that is the one invariant keeping
     * the design from being two independent clocks that happen to be close.
     */
    @Test
    void theServiceAndItsHandlersShareOneClock() {
        String module = moduleSource();
        int start = module.indexOf("this.phenomenonService = new PhenomenonService(");
        assertTrue(start >= 0, "the phenomenon service must still be constructed in registerBeans():\n"
                + module);
        int end = module.indexOf("this::announcePhenomenon);", start);
        assertTrue(end > start, "and the statement must still end at the announcer:\n" + module);
        String statement = module.substring(start, end);

        assertEquals(3, count(statement, "System::currentTimeMillis"),
                "the service plus its two handlers. A handler reading the wall clock itself instead "
                        + "would make its own deadline incomparable with the sweep's view of it, and "
                        + "the failure would be a phenomenon that runs one sweep too long or too "
                        + "short with nothing saying so.\n" + statement);
    }

    /**
     * The two handlers are handed the flame and the bubble services, which is the entire functional
     * content of the slice: they are the two multiplier fields those classes' own javadocs named as
     * unwritten.
     */
    @Test
    void theHandlersAreHandedTheFlameAndTheBubble() {
        String module = moduleSource();

        assertTrue(module.contains("this.flameService"),
                "the draught handler must take the flame service, not a copy of its lifetime "
                        + "number: the multiplier is state on a live registry and a copied constant "
                        + "would be read by nothing.\n" + module);
        assertTrue(module.contains("this.bubbleService"),
                "and the rain handler the bubble service, for the same reason.\n" + module);
        assertTrue(module.contains("fieldService"),
                "and the rain handler the field service, because watering every flower is the rain's "
                        + "substantive effect.\n" + module);
    }

    // ------------------------------------------------------------------ the frozen channel list

    /**
     * <b>No channel was added, and none needed to be.</b>
     *
     * <p>The brief this slice was given said {@code rg PHENOMENON} finds nothing in {@code BssChannel}.
     * It finds two constants: {@code PHENOMENON_START = "bss:phn-start"} and
     * {@code PHENOMENON_REMOVE = "bss:phn-remove"}, at lines 140 and 141, identical to the monolith's
     * {@code MessageChannel}. So the only acceptable outcome was to add nothing, and it is asserted
     * rather than trusted — including the count, which is the strongest form of that assertion.
     */
    @Test
    void noChannelWasAddedAndBothPayloadChannelsAlreadyExisted() {
        assertEquals("bss:phn-start", BssChannel.PHENOMENON_START);
        assertEquals("bss:phn-remove", BssChannel.PHENOMENON_REMOVE);

        List<String> declared = new ArrayList<>();
        for (Field field : BssChannel.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                try {
                    declared.add((String) field.get(null));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("BssChannel's constants are public final; if this "
                            + "throws, the class changed shape.", e);
                }
            }
        }
        assertEquals(101, declared.size(),
                "BssChannel declares exactly as many channels as it did before this slice - 101, of "
                        + "which bss:phn-start and bss:phn-remove are this subsystem's. A 102nd is a "
                        + "channel added silently, which BssChannel is frozen against.\n" + declared);
        assertEquals(declared.size(), declared.stream().distinct().count(),
                "and no two of them are the same string, which would be a rename by "
                        + "copy-and-paste:\n" + declared);
    }

    // ------------------------------------------------------------------ the payloads are inert

    /**
     * <b>Neither payload exists and neither is sent.</b>
     *
     * <p>Asserted on the compiled shape rather than on source text, because the class javadocs name
     * both payloads constantly while explaining why they are not sent — a substring check would fail
     * on this very file's neighbours.
     *
     * <p>And the structural half, which is the stronger claim: the service does not hold a
     * {@code MessageService}, and a payload's only transport on this platform <em>is</em> the
     * platform's own message service. So even a written payload class would have nowhere to go.
     */
    @Test
    void neitherPayloadExistsAndTheServiceHasNoMessageServiceToSendItWith() {
        for (String payload : List.of(
                "dev.matswuuu.simulator.beeswarm.phenomenon.payload.PhenomenonStartPayload",
                "dev.matswuuu.simulator.beeswarm.phenomenon.payload.PhenomenonRemovePayload")) {
            assertThrows(ClassNotFoundException.class, () -> Class.forName(payload),
                    payload + " EXISTS. Its only reader is beeswarm-mod-ui's PhenomenonStartPayloadListener"
                            + " / PhenomenonRemovePayloadListener, which add a row to an FXML HUD bar; "
                            + "this repository's mod is a twelve-line entrypoint and simulator-mod-ui "
                            + "has no client. Writing one would be inventing a client.");
        }

        for (Field field : PhenomenonService.class.getDeclaredFields()) {
            assertFalse(field.getType().getName().startsWith("dev.matswuuu.message"),
                    "PhenomenonService holds a " + field.getType().getSimpleName() + " field ("
                            + field.getName() + "). A message service is the only way a payload leaves "
                            + "this platform, so holding one would mean the inertness is a matter of "
                            + "which method calls send.");
        }
    }

    // ------------------------------------------------------------------ the config prefixes

    /**
     * All four prefixes bind and every number in them is the monolith's.
     *
     * <p>Bound through {@link BssTestConfigs}' one-recipe-per-prefix rule, so this is a claim about
     * the shipped file and not about a fixture.
     *
     * <p>The four re-keyings are visible as the differences from the monolith's own strings: kebab
     * becomes camel and Spring's {@code 10m} becomes {@code PT10M}. Everything else is verbatim.
     */
    @Test
    void allFourPrefixesBindAndCarryTheMonolithsNumbers() {
        PhenomenonConfiguration picker = BssTestConfigs.phenomenonConfig().get();
        assertNotNull(picker);
        assertEquals(Map.of(
                "rain", 0.5D,
                "draught", 0.5D,
                "goo-slime", 0.3D,
                "snow", 0.25D), picker.getProbability(),
                "all four weights verbatim, and note they sum to 1.55 - the monolith's weights are "
                        + "relative, not percentages");
        assertEquals(Duration.ofMinutes(15L), picker.getPeriod());

        DraughtPhenomenon draught = BssTestConfigs.draughtPhenomenonConfig().get();
        assertEquals(Duration.ofMinutes(10L), draught.getDuration());
        assertEquals(Set.of("rain", "snow"), draught.getConflictingPhenomenons());
        assertEquals(2.0D, draught.getFlameLifetimeMultiplier(),
                "the number that writes FlameService's lifetime multiplier - the writer slice 38 "
                        + "explicitly left missing");

        RainPhenomenon rain = BssTestConfigs.rainPhenomenonConfig().get();
        assertEquals(Duration.ofMinutes(10L), rain.getDuration());
        assertEquals(Set.of("draught"), rain.getConflictingPhenomenons());
        assertEquals(1.8D, rain.getBubbleSpawnProbabilityMultiplier(),
                "the number that writes BubbleService's spawn probability multiplier");

        SnowPhenomenon snow = BssTestConfigs.snowPhenomenonConfig().get();
        assertEquals(Duration.ofMinutes(5L), snow.getDuration());
        assertEquals(Set.of("draught", "rain"), snow.getConflictingPhenomenons());
    }

    /**
     * The prefix grants <b>no stat</b>, and the suite enforces the absence rather than trusting it.
     *
     * <p>The monolith's per-phenomenon {@code effect:} blocks are not carried, because there is no
     * global-effect registry on this platform. So the phenomenon prefixes are deliberately absent from
     * {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES} — that test fails a listed
     * prefix yielding zero references, so listing them would be a build failure rather than coverage.
     * This asserts the thing that would make the absence true.
     */
    @Test
    void thePhenomenonPrefixesGrantNoStat() {
        for (Object declaration : List.of(
                BssTestConfigs.draughtPhenomenonConfig().get(),
                BssTestConfigs.rainPhenomenonConfig().get(),
                BssTestConfigs.snowPhenomenonConfig().get())) {
            assertNull(StatReading.firstStatNameOf(declaration),
                    declaration.getClass().getSimpleName() + " carries a stat. The monolith's "
                            + "per-phenomenon `effect:` blocks are NOT carried - there is no "
                            + "global-effect registry on this platform and effect/ is frozen - so a "
                            + "stat here would mean one had been invented, and the prefix would "
                            + "have to join ConfigResourcesTest's STAT_REFERENCING_PREFIXES.");
        }
    }

    // ------------------------------------------------------------------ the two with no handler

    /**
     * Exactly two of the four configured phenomena have a handler, and the two that do not are named
     * here with the link each is waiting on.
     *
     * <p>Asserted as a set over the <em>config</em> rather than over the service, because the service's
     * own answer is already asserted in {@code PhenomenonServiceTest}: this is the "which" and that is
     * the "so what".
     */
    @Test
    void exactlyTwoOfTheFourConfiguredPhenomenaHaveAHandler() {
        Set<String> configured = new LinkedHashSet<>(
                BssTestConfigs.phenomenonConfig().get().getProbability().keySet());
        Set<String> withHandlers = Set.of(DraughtPhenomenon.ID, RainPhenomenon.ID);

        assertEquals(Set.of("rain", "draught", "goo-slime", "snow"), configured);
        assertEquals(Set.of("rain", "draught"), withHandlers,
                "the two whose effects have a ported target: a flame's lifetime multiplier and a "
                        + "bubble's spawn probability");

        Set<String> missing = new LinkedHashSet<>(configured);
        missing.removeAll(withHandlers);
        assertEquals(Set.of("goo-slime", "snow"), missing,
                "and the two that do not. snow needs a FlowerIceStateData in the FROZEN field/ "
                        + "package, or the biome rewrite that is refused as destructive; goo-slime "
                        + "needs NMS slime entities and a GooService that does not exist. Both stay "
                        + "in the probability map at their monolith weights and are filtered out of "
                        + "the picker with a warning - see PhenomenonService.undrawablePhenomenonIds");
    }

    // ------------------------------------------------------------------ what was not ported

    /**
     * <b>No command was ported</b>, and the platform's command concept is named so that the omission
     * is a decision with a reason rather than a gap nobody noticed.
     *
     * <p>The concept exists and is reachable: {@code SimulatorModule.registerCommands()} resolves
     * {@code ru.cristalix.core.commander.IBukkitCommanderService} off {@code CoreApi} and calls
     * {@code registerCommand(Command)} about twenty times, {@code BukkitCommand} has
     * {@code addSubCommand(Command)}, and the method is a {@code protected} hook a subclass overrides.
     * Verified with {@code javap -c} against the resolved {@code dev.matswuuu.simulator:plugin} jar
     * (build {@code acb07578}).
     *
     * <p>Why it is still not ported: the three commands are an operator convenience and not a link in
     * the chain — {@link PhenomenonService#update()} starts phenomena on its own — and neither the
     * service nor any of its types can be unit-tested beside a {@code ru.cristalix.core.commander}
     * class, because {@code ru.cristalix.core:bukkit-api} may not go on this module's test classpath.
     */
    @Test
    void noCommandWasPortedAndTheCompositionRootDoesNotOverrideRegisterCommands() {
        String module = moduleSource();

        // The DECLARATION, not the bare name: this file's own class comment quotes the platform's
        // hook order ("preInit() -> ... -> registerMessageListeners() -> registerCommands()"), so a
        // bare substring would fail on prose. The same reason
        // BssBoosterWiringTest asserts an absence of a class NAME and this prose lives with it.
        assertFalse(module.contains("void registerCommands("),
                "BeeSwarmSimulatorModule DECLARES registerCommands(). That is legitimate in "
                        + "principle - SimulatorModule registers the platform's twenty and the hook "
                        + "is protected - but this slice ports no command, so an override here would "
                        + "be registering something the phenomenon tests cannot see. If a later wave "
                        + "adds /phenomenon, delete this assertion and keep its javadoc.\n" + module);

        List<String> commandClasses = fileNamesIn(
                "src/main/java/dev/matswuuu/simulator/beeswarm/phenomenon");
        assertFalse(commandClasses.stream().anyMatch(name -> name.contains("Command")),
                "and no command class arrived in the phenomenon package: " + commandClasses);
    }

    /**
     * <b>No chunk listener arrived</b>, and the platform's answer is recorded here so the exclusion is
     * a finding rather than an omission.
     *
     * <p>{@code simulator-core} has no {@code ChunkLoadEvent} or {@code ChunkUnloadEvent} listener and
     * no chunk abstraction: {@code SimulatorModule.registerEventListeners()} registers only player,
     * chat, guide, quest, shop, donate, glossary, rebirth, awakening, battle pass, lootbox, tutorial,
     * permission, whitelist and world listeners — none of which mentions a chunk. What the platform
     * <em>does</em> offer is the raw Bukkit door: every one of those is an
     * {@code org.bukkit.event.Listener} handed to {@code pluginManager.registerEvents(...)} from that
     * overridable hook, and Bukkit has both chunk events. So a game could listen — there is simply no
     * abstraction, no chunk key of this project's own, and nothing for a listener to call, because the
     * goo slime it would stow and restore does not exist.
     *
     * <p>One thing is worth recording for the wave that does port it: the monolith keyed its
     * {@code unloadedSlimes} multimap on {@code org.bukkit.Chunk#getChunkKey()}, and
     * {@code dev.matswuuu.simulator.util.WorldUtils} in the resolved jar carries
     * {@code getChunkKey(int, int)}, {@code getChunkX(long)} and {@code getChunkZ(long)} — so a
     * platform-side chunk key does exist, behind a {@code net.minecraft.server.v1_12_R1}-typed utility
     * class.
     */
    @Test
    void noChunkListenerArrived() {
        List<String> files = fileNamesIn("src/main/java/dev/matswuuu/simulator/beeswarm/phenomenon");
        assertTrue(files.stream().noneMatch(name -> name.contains("Chunk")),
                "a ChunkLoad/ChunkUnload listener appeared in the phenomenon package: " + files);
    }

    /**
     * The announcement is vanilla chat and nothing else.
     *
     * <p>Asserted on the source because the claim is about which platform call the composition root
     * makes: {@code Player#sendMessage(String)} is the narrowest thing that puts a line in front of a
     * player with no mod, no channel and no new string, and it is the whole of what a player sees of
     * a phenomenon in this build.
     */
    @Test
    void theAnnouncementIsVanillaChat() {
        String module = moduleSource();

        assertTrue(module.contains("sendMessage(message)"),
                "the announcer must reach a player through Player#sendMessage. The monolith's "
                        + "MessageUtil.sendAll took a Wada Palette and an i18n key, neither of which "
                        + "this project has.\n" + module);
        assertFalse(module.contains("NotificationService"),
                "and it must not go through the platform's NotificationService: that is a "
                        + "Wada-coloured notification whose notification class does not resolve on "
                        + "this module's test classpath, and a plain chat line is both narrower and "
                        + "verifiable.\n" + module);
    }

    // ------------------------------------------------------------------ no client code

    @Test
    void noClientCodeAndNoPayloadListenerArrived() {
        List<String> files = fileNamesIn("src/main/java/dev/matswuuu/simulator/beeswarm/phenomenon");

        for (String name : files) {
            assertFalse(name.contains("Client"), "client code in phenomenon/: " + name);
            assertFalse(name.contains("PayloadListener"), "a payload listener in phenomenon/: " + name);
            assertFalse(name.contains("Element"), "a HUD element in phenomenon/: " + name);
        }
        assertTrue(files.contains("PhenomenonService.java") && files.contains("PhenomenonHandler.java")
                        && files.contains("PhenomenonData.java")
                        && files.contains("BasePhenomenonHandler.java"),
                "the whole of the monolith's core, ported: " + files);
    }

    // ------------------------------------------------------------------ readers

    /** A tiny reflective reader, so "does this declaration carry a stat" is one line per prefix. */
    private static final class StatReading {

        private StatReading() {
        }

        /** The name of the first {@code dev.matswuuu.simulator.stat.Stat} field found, or null. */
        static String firstStatNameOf(Object declaration) {
            for (Class<?> type = declaration.getClass();
                 type != null && type.getName().startsWith("dev.matswuuu.simulator.");
                 type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (!dev.matswuuu.simulator.stat.Stat.class.isAssignableFrom(field.getType())) {
                        continue;
                    }
                    try {
                        field.setAccessible(true);
                        dev.matswuuu.simulator.stat.Stat stat =
                                (dev.matswuuu.simulator.stat.Stat) field.get(declaration);
                        return stat == null ? null : stat.getName();
                    } catch (ReflectiveOperationException | RuntimeException e) {
                        throw new AssertionError("Cannot read " + field.getName() + " off "
                                + declaration.getClass().getSimpleName(), e);
                    }
                }
            }
            return null;
        }
    }

    private static String moduleSource() {
        return read("src/main/java/dev/matswuuu/simulator/beeswarm", "BeeSwarmSimulatorModule.java");
    }

    private static String read(String relativeDirectory, String fileName) {
        for (String root : List.of("", "plugin/")) {
            Path path = Path.of(root, relativeDirectory, fileName);
            if (Files.isRegularFile(path)) {
                try {
                    return Files.readString(path);
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot read " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find " + relativeDirectory + "/" + fileName + " under "
                + Path.of("").toAbsolutePath() + ". This test reads the tree from disk because its "
                + "contents are the claim; if the module moved, fix the path here rather than "
                + "skipping the assertion.");
    }

    /** Every file in a source directory, by name, sorted. */
    private static List<String> fileNamesIn(String relativeDirectory) {
        for (String root : List.of("", "plugin/")) {
            Path path = Path.of(root, relativeDirectory);
            if (Files.isDirectory(path)) {
                try (Stream<Path> files = Files.list(path)) {
                    return files.map(p -> p.getFileName().toString()).sorted().toList();
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot list " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find " + relativeDirectory + " under "
                + Path.of("").toAbsolutePath());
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

}