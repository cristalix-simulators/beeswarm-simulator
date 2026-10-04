package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.simulator.beeswarm.bubble.BubbleService;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Everything the flame and bubble slices claim about the composition root, the two config prefixes,
 * the frozen channel list and the payloads — asserted from source and from bound config, because
 * nothing in this repository can invoke {@code registerBeans()} without a live server.
 *
 * <p>Same technique and same reason as {@code BssTokenWiringTest},
 * {@code BssSprinklerWiringTest} and {@code BssStructureWiringTest}. Nine claims:
 *
 * <ol>
 *   <li>both services are built once, and neither is handed out by the composition root;</li>
 *   <li>both sweeps ARE scheduled, through {@code SafeScheduler}, at the monolith's periods;</li>
 *   <li>the gather handler really does call its listener, on the monolith's condition;</li>
 *   <li><b>no channel was added</b> — {@code BssChannel} is frozen and already carried both;</li>
 *   <li><b>neither payload is sent</b>, and nothing replaces it;</li>
 *   <li>the two config prefixes bind, and their numbers are the monolith's;</li>
 *   <li><b>the retyping is real</b>: both heat buffs are {@link FlatStat} for {@code flat}-declared
 *       names, and the shipped YAML says {@code flat};</li>
 *   <li>{@code BssBeeType.passives} carries exactly the four entries the monolith's
 *       {@code beeType.yml} did — the correction that made either subsystem possible;</li>
 *   <li>neither package contains client code.</li>
 * </ol>
 */
class BssFlameWiringTest {

    /**
     * A class that extends Bukkit's {@code Event}. Compiled once because
     * {@link #noClassInTheModuleIsABukkitEvent()} walks every source file in the module with it, and
     * the pattern is the assertion rather than an implementation detail of it.
     */
    private static final Pattern EXTENDS_BUKKIT_EVENT = Pattern.compile("extends\\s+Event\\b");

    // ------------------------------------------------------------------ the composition root

    @Test
    void bothServicesAreBuiltExactlyOnce() {
        String module = moduleSource();

        assertEquals(1, count(module, "new FlameService("),
                "the flame service is built exactly once. Two would mean two registries, and a flame "
                        + "spawned into one could never be paid out of the other.\n" + module);
        assertEquals(1, count(module, "new BubbleService("),
                "and the same for the bubble, whose registry is separate on purpose - a Set where a "
                        + "flame's is a keyed cache.\n" + module);
    }

    @Test
    void neitherServiceIsAFieldOfTheCompositionRootBecauseTheirReadersAreTheTwoSweeps() {
        // A LIST OF FIELD DECLARATIONS, not a substring of a `new` statement. That is the whole
        // mechanism change and it is stronger in both directions: it sees every argument of the old
        // three-component record (the statement it replaced had to be extracted to a semicolon
        // because a `[^)]*` pattern could only ever see the first argument), and it sees a field
        // under any name or type rather than only the one this file happens to spell.
        //
        // Both services ARE fields of the module - postInit() schedules their sweeps off them - so
        // neither "no field of this name" nor "no field among the three the bundle hands out" is the
        // claim, and the second would be vacuous anyway because `handedOutServices()` is filtered to
        // three types and could never contain these two under any edit. The claim that is neither is
        // the one this file can make: the player initializer, which is the only class holding a
        // reference to the module, reads neither field.
        assertEquals(0, BssItemWiringTest.initializerReadsOf("flameService"),
                "the player initializer reads the flameService field. Its readers are the "
                        + "sweep scheduled in postInit() and the gather listener composed below, "
                        + "neither of which goes through the player initializer - so a reader there "
                        + "would be the lie the bundle exists to prevent:\n" + moduleSource());
        assertEquals(0, BssItemWiringTest.initializerReadsOf("bubbleService"),
                "and the same for the bubble:\n" + moduleSource());
    }

    @Test
    void bothSweepsAreScheduledThroughSafeSchedulerAtTheMonolithsPeriods() {
        String module = moduleSource();

        assertTrue(module.contains("FlameService.TASK_NAME") && module.contains("FlameService.PERIOD_TICKS"),
                "the flame sweep must be scheduled by name and period, both of which are constants "
                        + "on the service. A sweep that read neither would be a task whose period "
                        + "nobody could find.\n" + module);
        assertTrue(module.contains("BubbleService.TASK_NAME")
                        && module.contains("BubbleService.PERIOD_TICKS"),
                "and the same for the bubble, whose period is the monolith's 500 MILLISECONDS.\n"
                        + module);
        // STRONGER since the phenomenon slice, and the change is not only the number. It used to
        // assert a bare count of 4 with a comment naming them; a count can only be satisfied by
        // adding a fifth, and it cannot say WHICH five. Naming the task-name constants turns it
        // into a claim about the set - so a ninth sweep would fail on the count AND a renamed or
        // deleted one would fail on the name, instead of the two being able to trade places.
        //
        // It is not weakened: "one of these scheduled twice" is still covered, and more sharply,
        // because each name is now required to appear rather than merely counted. The seventh is the
        // flower-state expiry sweep, added when `field/` was unfrozen: the monolith scheduled it as
        // its own `FlowerStateUpdateScheduled`, and without it a wet flower kept its boosted
        // regrowth period for life. The eighth is the sprout sweep, and it is the one this test most
        // wants named: it is the only sweep in the file that PAYS anything, so a version of it that
        // died silently would freeze every sprout in the game and the log would say nothing.
        //
        // The NINTH was the ant challenge sweep, added by the ant-challenge slice, and that was the
        // second time the count and the list had to move together - which is the point of the list.
        // The ant challenge's AntChallengeInfoUpdateScheduled is the second sweep that pays (a
        // finished challenge's reward band), so the same silent death would leave every expired
        // challenge in its PlayerAntChallengeData state forever with no reward, no teleport back to
        // spawn and no end packet.
        //
        // The TENTH was the celebration sweep, and it is the THIRD time these two have moved together.
        // It is the mirror image of the ant challenge's failure mode and the reason it is named
        // rather than counted: the sweep only ADDS and REMOVES, so a version that died silently
        // would leave the easter bunnies standing forever after their window closed, and the end
        // sweep is the only thing that would ever take them down. One dead task, permanent NPCs,
        // nothing in the server output. It is also the THIRD sweep that pays (the certain egg a
        // player who finds every bunny gets).
        //
        // AND BACK TO NINE, when the phenomenon system was removed. That is the FOURTH time these
        // two have moved together and the first time one has gone DOWN rather than up. The count is
        // the weaker half of this assertion and the enumeration below is why deleting a sweep is not
        // a way to pass it: the phenomenon sweep cannot be satisfied by renaming another one,
        // because each name must appear exactly once and the final assertion requires every
        // scheduleRepeating call to pass a TASK_NAME constant no other sweep shares.
        //
        // What removing it cost is worth recording, because both of the multiplier fields the
        // phenomenon handlers were the FIRST producers of are back to having no writer at all:
        // `FlameService.setLifetimeMultiplier` and `BubbleService.setSpawnProbabilityMultiplier`
        // are now written by nothing outside their own tests, so both services read their
        // multipliers at 1.0 for the whole life of the server. That is the state the flame and
        // bubble slices shipped in, and the state their setters and their own tests still hold.
        // `noPhenomenonSweepSurvivesAnywhereInTheCompositionRoot` is the absence claim beside this
        // one; it is deliberately a separate test rather than an eleventh clause here, because
        // "the file does not mention phenomena" is a different statement from "the file schedules
        // eight named sweeps" and either can fail without the other.
        //
        // AND BACK TO EIGHT, when the celebration system was removed. That is the FIFTH time these
        // two have moved together. Nothing was weakened by it and the reason is worth being exact
        // about, because the celebration sweep was the only one of the ten that neither added nor
        // removed per-player state: it added and removed NPC entities, so a version that died
        // silently would have left easter bunnies standing forever once their window closed. That
        // argument is now history rather than a live concern - the shipped window closed in May
        // 2025, so the sweep's range test could not pass at all - which is precisely why deleting
        // the sweep is a removal of a dormant subsystem rather than a regression in a live one.
        // The ant challenge sweep is last again, which `BssAntChallengeWiringTest
        // .theModuleSweepCountCommentIsNotStale` is what stops from going stale a third time.
        assertEquals(8, count(module, "SafeScheduler.scheduleRepeating("),
                "eight sweeps: the effect expiry and the sprinkler from earlier slices, the flame "
                        + "and the bubble from slice 38, the walking-passive sweep from slice 40, "
                        + "the flower-state expiry sweep from the field unfreeze, the sprout sweep "
                        + "from the sprout slice, and the ant challenge sweep from the ant-challenge "
                        + "slice. "
                        + "A ninth would be a sweep this test has never "
                        + "heard of; one of these scheduled twice would pay every flame twice, "
                        + "because Bukkit runs two independent timers.\n" + module);
        //
        // NOT WEAKENED, and the reason is the list rather than the number. "One of these scheduled
        // twice" is still covered and more sharply, because each name must APPEAR exactly once
        // rather than merely be counted - so the two properties can no longer trade places, and the
        // final assertion below also requires that every sweep passes a TASK_NAME constant, so a
        // ninth could not be satisfied by renaming an existing one.
        //
        // The identifiers, as source text, rather than the constants' VALUES: `BssEffectService
        // .TASK_NAME` is the string "beeswarm-effect-expiry", and that string appears nowhere in the
        // composition root - the task name reaches `scheduleRepeating` as the value of a constant read
        // from the class. So this asserts on what the file actually writes. The literals are here
        // because a source-text assertion cannot take a class reference.
        List<String> taskNameIdentifiers = List.of(
                "BssEffectService.TASK_NAME",
                "SprinklerService.TASK_NAME",
                "FlameService.TASK_NAME",
                "BubbleService.TASK_NAME",
                "WalkingPassiveService.TASK_NAME",
                "FieldService.STATE_SWEEP_TASK_NAME",
                "SproutService.TASK_NAME",
                "AntChallengeService.TASK_NAME");
        int named = 0;
        for (String identifier : taskNameIdentifiers) {
            int occurrences = count(module, identifier);
            assertEquals(1, occurrences,
                    identifier + " must appear exactly once in the composition root: a second would "
                            + "be the same sweep scheduled on two independent Bukkit timers, and a "
                            + "missing one is a task nobody named.\n" + module);
            named += occurrences;
        }
        assertEquals(count(module, "SafeScheduler.scheduleRepeating("), named,
                "every scheduled sweep must pass a TASK_NAME constant, and no two of them may share "
                        + "one - otherwise SafeScheduler's log lines could not tell two dead tasks "
                        + "apart and this count would be satisfiable by renaming.\n" + module);
    }

    /**
     * The phenomenon system is gone from the composition root, and this is the claim that says so.
     *
     * <p><b>Deliberately separate from {@link #bothSweepsAreScheduledThroughSafeSchedulerAtTheMonolithsPeriods()}
     * and stronger than a count going down.</b> That test says the file schedules nine named sweeps
     * and names them; a tenth re-added under a name it already knows would be caught there, but a
     * phenomenon sweep rebuilt under a <em>new</em> service name would simply push the count to ten
     * and fail on the count — which is a build failure, but one whose message says "a sweep this
     * test has never heard of" rather than "you removed the phenomenon system and it is back".
     * This one is written to fail on the subsystem, not on the arithmetic.
     *
     * <p><b>Case-insensitive over the whole file, not just the identifiers.</b> A leftover import, a
     * field, an accessor nothing calls, or a paragraph of javadoc still describing a phenomenon sweep
     * all fail here. That last case is the point: the removal invalidates every comment that named
     * the system <em>by definition</em>, and a stale javadoc is a lie a compiler cannot see. A
     * source-text assertion is the only thing in this repository that can catch one.
     *
     * <p>The package is asserted gone separately, by {@code BssFlameWiringTest}'s own directory
     * listing companion {@link #thePhenomenonPackageIsGone()} — a comment can be wrong while the code
     * is right, and code can be right while the file is still on disk.
     */
    @Test
    void noPhenomenonSweepSurvivesAnywhereInTheCompositionRoot() {
        String module = moduleSource();
        String lower = module.toLowerCase(java.util.Locale.ROOT);

        assertEquals(-1, lower.indexOf("phenomenon"),
                "the composition root still mentions the phenomenon system. It was removed outright -"
                        + " package, four config prefixes, configs/phenomenon.yml, the sweep and both"
                        + " handler seams - so a surviving import, field, accessor or javadoc"
                        + " paragraph is litter that names a class which no longer exists.\n"
                        + firstOccurrence(module, lower, "phenomenon"));
        assertEquals(-1, lower.indexOf("stormeverywhere"),
                "stormEverywhere was WorldWeather's only production implementation and the rain"
                        + " handler's only caller. With the phenomenon system gone it reads nothing,"
                        + " so keeping it is a private method nothing calls.\n"
                        + module);
    }

    /**
     * The {@code phenomenon/} package directory does not exist, at either source root.
     *
     * <p>The other half of {@link #noPhenomenonSweepSurvivesAnywhereInTheCompositionRoot()}: that one
     * reads one file, and this one reads a directory listing, so neither can pass while the other
     * fails. A deleted class that had no wiring left behind — a config bean, a handler interface, an
     * enum — would compile fine and be caught only here.
     */
    @Test
    void thePhenomenonPackageIsGone() {
        for (String root : List.of("", "plugin/")) {
            Path directory = Path.of(root, "src/main/java/dev/matswuuu/simulator/beeswarm/phenomenon");
            assertFalse(Files.exists(directory),
                    directory + " exists. The phenomenon system was removed, so this is dead source"
                            + " on disk: it compiles, nothing registers it, and the next reader finds"
                            + " twelve files that look live.");
        }
    }

    /**
     * No celebration code survives in the composition root.
     *
     * <p><b>The successor to the deleted {@code BssCelebrationWiringTest}'s
     * {@code theServiceAndTheManagerAreBuiltExactlyOnce}, and deliberately narrower than the
     * phenomenon sweep above.</b> That one is case-insensitive over the whole file <em>including
     * comments</em>, and it can be, because nothing left behind needs the word. Here several
     * comments deliberately do: {@code BeeSwarmSimulatorModule}'s class comment explains why the
     * celebration slice added a logger and why that logger is gone again, the
     * {@code antChallengeService} field records that its sweep has been last twice, and
     * {@code postInit()}'s ant-challenge comment says the celebration sweep put a tenth behind it.
     * A sweep that failed on those would be a sweep that forbids documenting a removal, so this one
     * asserts against the <b>code</b> instead — comments and string literals stripped — and lets
     * the prose stand.
     *
     * <p>What that costs and why it is still enough: a stripped-code needle cannot be satisfied by a
     * comment, and a dead import, a field, an accessor, a {@code new CelebrationService(} or a
     * {@code scheduleRepeating} call is code. {@link #bothSweepsAreScheduledThroughSafeSchedulerAtTheMonolithsPeriods()}
     * is the other half, and it is the one that would notice a re-added <em>sweep</em> — a count of
     * {@code scheduleRepeating} calls and an enumeration that no longer names
     * {@code CelebrationService.TASK_NAME}.
     */
    @Test
    void noCelebrationCodeSurvivesInTheCompositionRoot() {
        String code = stripComments(moduleSource()).toLowerCase(java.util.Locale.ROOT);

        for (String needle : List.of("celebration", "easterbunnyport", "easter_bunny_point",
                "easterbunnyscale", "grantEasterReward".toLowerCase(java.util.Locale.ROOT))) {
            assertEquals(-1, code.indexOf(needle),
                    "the composition root's CODE still contains `" + needle + "`. The celebration "
                            + "system was removed outright - package, config prefix, "
                            + "configs/celebration.yml, the sweep, both Wada seam suppliers, the two "
                            + "public constants and the reward grant - so a surviving import, field, "
                            + "accessor or statement is litter naming a class which no longer "
                            + "exists.\n" + firstOccurrence(moduleSource(),
                            moduleSource().toLowerCase(java.util.Locale.ROOT), needle));
        }
        // The logger is the third thing the removal took, and it is the one a reader would not
        // predict: `log` had exactly two readers and both were the boot-time warnings about the
        // `easter-bunny` map point, so @Slf4j had no reader either. Asserted through the source
        // because Lombok's generated field appears in no source line - which is also why
        // BssItemWiringTest's declaredFields() sweep could neither count it nor hide one.
        assertFalse(stripComments(moduleSource()).contains("@Slf4j"),
                "the composition root is annotated @Slf4j again with nothing reading `log`. Every "
                        + "boot-time warning in this repository lives in the class that can see the "
                        + "failure (StructurePlacements.resolve, StructureNpcPlacer); the celebration "
                        + "wiring was the one exception and it is gone.");
    }

    /**
     * The {@code celebration/} package directory does not exist, at either source root.
     *
     * <p>The other half of {@link #noCelebrationCodeSurvivesInTheCompositionRoot()}: that one reads
     * one file's code, and this one reads a directory listing, so neither can pass while the other
     * fails. Five classes with no wiring left behind — {@code Celebration},
     * {@code CelebrationService}, {@code EasterCelebrationConfiguration},
     * {@code CelebrationEasterManager}, {@code EasterBunnyPort} — would compile fine against a dead
     * config class and be caught only here.
     */
    @Test
    void theCelebrationPackageIsGone() {
        for (String root : List.of("", "plugin/")) {
            Path directory = Path.of(root, "src/main/java/dev/matswuuu/simulator/beeswarm/celebration");
            assertFalse(Files.exists(directory),
                    directory + " exists. The celebration system was removed, so this is dead source"
                            + " on disk: it compiles, nothing registers it, and the next reader finds"
                            + " five files that look live.");
        }
    }

    /**
     * No file's <b>code</b> names a celebration class or the celebration package.
     *
     * <p>This is the whole-tree version of {@link #noCelebrationCodeSurvivesInTheCompositionRoot()},
     * and it exists because the composition root is only one file. Four more held real code when
     * the system was removed — {@code BeeSwarmConfigModule}'s supplier field and its
     * {@code registerConfig} call, {@code BeeSwarmPlayer}'s per-player set and
     * {@code BeeSwarmPlayerDocument}'s field, write block and read block — and none of them is in
     * the composition root, so the sweep above would not have noticed any of them.
     *
     * <p><b>Comments are stripped and the needle is {@code beeswarm.celebration}, not the word
     * {@code celebration}.</b> That is the same trade the sweep above makes and for the same reason.
     * It is narrower than a bare {@code celebration} in one specific way that is worth stating:
     * {@code AbilityCatalogueTest}, {@code BssAbilityEffectTest} and
     * {@code BssAbilityWiringTest} all mention the <em>easter-bunny ability</em>, which is a
     * surviving feature under {@code ability/easterbunny/} and is none of this slice's business. A
     * bare-word sweep would have to exclude them by hand; the package needle needs no exclusion,
     * because no surviving file imports or names the celebration package.
     */
    @Test
    void noCodeInTheTreeNamesTheCelebrationPackage() {
        Path root = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm");
        assertTrue(Files.isDirectory(root), "cannot find " + root.toAbsolutePath()
                + ", so every assertion below would pass vacuously");

        List<String> offenders = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String code = stripComments(readSourceQuietly(file));
                if (code.contains("beeswarm.celebration") || code.contains("CelebrationService")
                        || code.contains("CelebrationEasterManager")
                        || code.contains("EasterCelebrationConfiguration")) {
                    offenders.add(root.relativize(file).toString());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot walk " + root, e);
        }

        assertEquals(List.of(), offenders,
                "these files' CODE still names a celebration class or the celebration package. The "
                        + "system was removed outright, so a surviving import, field or call is "
                        + "litter naming a class which no longer exists. Comments are stripped and "
                        + "the needle is the package or a class name rather than the bare word, "
                        + "because the easter-bunny ABILITY survives under ability/easterbunny/ and "
                        + "is a different feature.\n" + offenders);
    }

    /**
     * No class in the module is a Bukkit {@code Event}.
     *
     * <p><b>This is a claim the deleted {@code BssCelebrationWiringTest} made in its javadoc and
     * never checked.</b> Its {@code thePackageDeclaresNoBukkitEventAndTheModuleDeclaresNoneAtAll}
     * iterated the celebration package's own sources, so "the whole module contains zero classes
     * extending {@code org.bukkit.event.Event}" was asserted by a test that could only see five
     * files. The claim is still true — measured over {@code src/main}, zero files — and it is the
     * platform fact that decided the port's shape, because it is why the monolith's
     * {@code CelebrationStartEvent}/{@code CelebrationEndEvent} became two {@code Consumer} seams
     * instead of an event bus this project does not have. Now that the class documenting it is
     * gone, the claim is pinned here where it is actually measured.
     */
    @Test
    void noClassInTheModuleIsABukkitEvent() {
        Path root = Path.of("src/main/java");
        assertTrue(Files.isDirectory(root), "cannot find " + root.toAbsolutePath()
                + ", so every assertion below would pass vacuously");

        List<String> offenders = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                if (EXTENDS_BUKKIT_EVENT.matcher(stripComments(readSourceQuietly(file))).find()) {
                    offenders.add(root.relativize(file).toString());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot walk " + root, e);
        }

        assertEquals(List.of(), offenders,
                "a class in the module extends Bukkit's Event. This platform has no custom-event "
                        + "surface, so a class doing that could never be dispatched to: every "
                        + "listener-shaped need in this repository is a Consumer seam or a payload "
                        + "channel instead.\n" + offenders);
    }

    /** {@link #moduleSource()} with block and line comments removed, so an assertion about what the
     *  code DOES cannot be satisfied - or defeated - by prose that documents it. Naive by design and
     *  adequate here, exactly as {@code BssAntChallengeWiringTest.moduleCode()} is. */    private static String stripComments(String source) {
        String withoutBlocks = source.replaceAll("(?s)/\\*.*?\\*/", "");
        StringBuilder stripped = new StringBuilder(withoutBlocks.length());
        for (String line : withoutBlocks.split("\n", -1)) {
            int comment = line.indexOf("//");
            stripped.append(comment >= 0 ? line.substring(0, comment) : line).append('\n');
        }
        return stripped.toString();
    }

    /** {@link #read(String, String)} for a path this class already holds, rather than a name pair. */
    private static String readSourceQuietly(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file
                    + ". This would make the absence assertions above vacuously pass.", e);
        }
    }

    /** The line carrying the first case-insensitive hit, so a failure names where to look. */
    private static String firstOccurrence(String module, String lower, String needle) {
        int at = lower.indexOf(needle);
        if (at < 0) {
            return "";
        }
        int from = module.lastIndexOf('\n', at) + 1;
        int to = module.indexOf('\n', at);
        return "first at line " + module.substring(0, at).chars().filter(c -> c == '\n').count() + ": "
                + module.substring(from, to < 0 ? module.length() : to);
    }

    /**
     * The periods are the monolith's, and they are not the same number.
     *
     * <p>{@code @Scheduled(fixedRate = 1, TimeUnit.SECONDS)} for the flame and
     * {@code @Scheduled(fixedRate = 500, TimeUnit.MILLISECONDS)} for the bubble. Both asserted
     * against the constants rather than against the module text so a typo in either class fails here
     * instead of only at runtime.
     */
    @Test
    void theTwoPeriodsAreTheMonolithsAndTheyDiffer() {
        assertEquals(20L, FlameService.PERIOD_TICKS, "one second");
        assertEquals(10L, BubbleService.PERIOD_TICKS, "half a second");
        assertEquals(2.0D, FlameService.HEAT_RADIUS_SQUARED, "the monolith's `distanceSquared > 2`");
        assertEquals(2.0D, BubbleService.POP_RADIUS_SQUARED, "and the same literal on the bubble");
    }

    @Test
    void theGatherHandlerIsGivenTheListenerAndTheListenersAreComposedIntoOne() {
        String module = moduleSource();

        assertEquals(1, count(module, "new FlameGatherListener("),
                "one flame listener. Two would mean two gates and two rolls per accepted gather.\n"
                        + module);
        assertEquals(1, count(module, "new BubbleGatherListener("),
                "and one bubble listener.\n" + module);
        assertTrue(module.contains("onGathered"),
                "the composed Consumer must reach ServerBeeGatherHandler under the name the handler "
                        + "documents it as. Without it the handler has nothing to fire and the "
                        + "monolith's BeeGatherEvent is still a recorded omission.\n" + module);
    }

    // ------------------------------------------------------------------ the frozen channel list

    /**
     * <b>No channel was added.</b>
     *
     * <p>Both payload channels already existed in the frozen {@code commons} list, identical to the
     * monolith's {@code MessageChannel}: {@code FLAME_SPAWN = "bss:flame-spawn"} at line 135 and
     * {@code BUBBLE_SPAWN = "bss:bubble-spawn"} at line 136. So this slice's only acceptable outcome
     * was to add nothing, and it is asserted rather than trusted.
     */
    @Test
    void noChannelWasAddedAndBothPayloadChannelsAlreadyExisted() {
        assertEquals("bss:flame-spawn", BssChannel.FLAME_SPAWN);
        assertEquals("bss:bubble-spawn", BssChannel.BUBBLE_SPAWN);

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
                        + "which bss:flame-spawn and bss:bubble-spawn are these two subsystems'. A "
                        + "102nd is a channel added silently, which BssChannel is frozen against.\n"
                        + declared);
        assertEquals(declared.size(), declared.stream().distinct().count(),
                "and no two of them are the same string, which would be a rename by "
                        + "copy-and-paste:\n" + declared);
    }

    // ------------------------------------------------------------------ the payloads are inert

    /**
     * <b>Neither payload is sent, and nothing replaces it.</b>
     *
     * <p>Checked over the concatenated source of both packages rather than over one file, because
     * "the payload is inert" is a claim about a family and not about a class: the monolith's
     * {@code sendData} was the only writer and it lived on the service.
     *
     * <p>The absence that matters is {@code messageService}. A payload's only transport on this
     * platform is the platform's own {@code MessageService}, and neither service takes one — so
     * there is no path by which either could reach a client even if a sender were written. That is
     * stronger than asserting {@code SpawnFlamesPayload} is never constructed, and it is why the
     * assertion is on the field's absence.
     */
    @Test
    void neitherPayloadIsSentAndNeitherServiceHasAMessageServiceToSendItWith() {
        // Asserted on the COMPILED SHAPE rather than on source text, because the class javadocs
        // name both payloads constantly while explaining why they are not sent - a substring check
        // would fail on this very file's neighbours and be satisfied by a comment that a payload had
        // been sent.
        for (String payload : List.of(
                "dev.matswuuu.simulator.beeswarm.flame.payload.SpawnFlamesPayload",
                "dev.matswuuu.simulator.beeswarm.bubble.payload.SpawnBubblesPayload")) {
            assertThrows(ClassNotFoundException.class, () -> Class.forName(payload),
                    payload + " EXISTS. Its only reader is a beeswarm-mod-mob PayloadListener drawing "
                            + "particles and a client-side GeodesicDome mesh, this repository's mod "
                            + "module is a twelve-line entrypoint, and the platform has no world "
                            + "display that could honestly carry a flame or a bubble: the assets are "
                            + "resources/textures/passive/{gathering_flame,gathering_bubble}.png and "
                            + "a mesh built from no file this repository ships. Writing one would be "
                            + "inventing a client.");
        }

        // And the structural half: a payload's only transport on this platform is the platform's own
        // MessageService, so a service that does not take one cannot send one even if a writer were
        // added. That is a stronger claim than "sendData was not called".
        for (Class<?> service : List.of(FlameService.class, BubbleService.class)) {
            for (Field field : service.getDeclaredFields()) {
                assertFalse(field.getType().getName().startsWith("dev.matswuuu.simulator.message"),
                        service.getSimpleName() + " holds a " + field.getType().getSimpleName()
                                + " field (" + field.getName() + "). A message service is the only "
                                + "way a payload leaves this platform, so holding one would mean the "
                                + "inertness is a matter of which method calls send.");
            }
        }
    }

    /** No client class and no wire reader arrived in either package. */
    @Test
    void neitherPackageContainsClientCode() {
        List<String> flame = fileNamesIn("src/main/java/dev/matswuuu/simulator/beeswarm/flame");
        List<String> bubble = fileNamesIn("src/main/java/dev/matswuuu/simulator/beeswarm/bubble");

        for (String name : flame) {
            assertFalse(name.contains("Client"), "client code in flame/: " + name);
            assertFalse(name.contains("PayloadListener"), "a payload listener in flame/: " + name);
        }
        for (String name : bubble) {
            assertFalse(name.contains("Client"), "client code in bubble/: " + name);
            assertFalse(name.contains("PayloadListener"), "a payload listener in bubble/: " + name);
            assertFalse(name.contains("Geodesic"), "the client-only dome mesh in bubble/: " + name);
        }
        assertTrue(flame.contains("FlameService.java") && flame.contains("Flame.java"));
        assertTrue(bubble.contains("BubbleService.java") && bubble.contains("Bubble.java"));
    }

    // ------------------------------------------------------------------ the two config prefixes

    /**
     * Both prefixes bind, and every number in them is the monolith's.
     *
     * <p>Bound through {@link BssTestConfigs}' one-recipe-per-prefix rule rather than through a
     * hand-built bean, so this is a claim about the shipped files and not about a fixture.
     *
     * <p>The two re-keyings this slice had to make are visible as the two differences from the
     * monolith's own strings: the durations are ISO-8601 rather than Spring's {@code 4s}, and the
     * keys are camelCase rather than kebab. Everything else is verbatim.
     */
    @Test
    void bothConfigPrefixesBindAndCarryTheMonolithsNumbers() {
        FlameConfiguration flame = BssTestConfigs.flameConfig().get();
        assertNotNull(flame);
        assertAllValues(Map.of(
                "patchesCollect", 9,
                "gatherSpawnProbability", 0.1D,
                "redBeeMultiplier", 0.02D,
                "giftedRedBeeMultiplier", 0.04D,
                "beeLevelMultiplier", 0.1D), "flame.yml's numbers", flame);

        var bubble = BssTestConfigs.bubbleConfig().get();
        assertNotNull(bubble);
        assertAllValues(Map.of(
                "patchesCollect", 29,
                "gatherSpawnProbability", 0.25D,
                "giftedBlueBeeMultiplier", 0.15D,
                "beeLevelMultiplier", 0.05D), "bubble.yml's numbers", bubble);

        assertEquals(Duration.ofSeconds(4L), flame.getLifetime());
        assertEquals(Duration.ofSeconds(4L), bubble.getLifetime());
        assertEquals(Duration.ofSeconds(3L), flame.getFlameHeat().getDuration());
        assertEquals(20, flame.getFlameHeat().getMaxAmount());

        // The two pollen maps are mirror images, and that is the design and not a copy-paste:
        // a flame pays most in red and least in blue; a bubble does the opposite.
        assertEquals(Map.of(PollenColor.RED, 4, PollenColor.WHITE, 2, PollenColor.BLUE, 1),
                flame.getPollenPerColor());
        assertEquals(Map.of(PollenColor.RED, 4, PollenColor.WHITE, 6, PollenColor.BLUE, 8),
                bubble.getPollenPerColor());
    }

    /** Reads a named field reflectively so the two configs above are asserted as one table. */
    private static void assertAllValues(Map<String, ? extends Number> expected, String what,
                                        Object config) {
        for (Map.Entry<String, ? extends Number> entry : expected.entrySet()) {
            double actual;
            try {
                Field field = config.getClass().getDeclaredField(entry.getKey());
                field.setAccessible(true);
                actual = ((Number) field.get(config)).doubleValue();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot read " + entry.getKey() + " off "
                        + config.getClass().getSimpleName(), e);
            }
            assertEquals(entry.getValue().doubleValue(), actual, 1e-9,
                    what + ": " + entry.getKey());
        }
    }

    // ------------------------------------------------------------------ the retyping

    /**
     * THE retyping, asserted from three sides so it cannot be a claim about one of them.
     *
     * <ol>
     *   <li><b>The bound YAML's buffs are {@link FlatStat}.</b> The config guard in
     *       {@code ConfigResourcesTest} already fails the build if they drift from
     *       {@code simulator.stat}; this says what they currently are.</li>
     *   <li><b>{@code stat.yml} declares both names {@code flat}.</b> Read from the bound
     *       {@code StatConfig}, which is the same object the guard compares against.</li>
     *   <li><b>The Java defaults are {@link FlatStat} too</b>, because the monolith shipped its
     *       {@code buffs:} block COMMENTED OUT and the field initialiser is what ran.</li>
     * </ol>
     *
     * <p>A {@link PercentStat} would satisfy the first and third and fail the second, and would then
     * be dropped at runtime by {@code Stat.canMerge} — which compares {@code getClass()} and has no
     * else branch in {@code SimulatorPlayer.getStatValue}. A flame that heats the air and buffs
     * nobody, with no log.
     */
    @Test
    void theHeatBuffsAreFlatStatsForFlatDeclaredNames() {
        FlameHeatProperties heat = BssTestConfigs.flameConfig().get().getFlameHeat();
        assertEquals(2, heat.getBuffs().size(), "the monolith's two buffs, and no more");

        var declared = BssTestConfigs.statConfig().get().getStats().stream()
                .filter(definition -> definition.getName().equals(BeeStatNames.pollen(PollenColor.RED))
                        || definition.getName().equals(BeeStatNames.BEE_ATTACK))
                // `instanceof` rather than a getType(), because the platform's StatDefinition carries
                // its type as a SUBTYPE - PercentStatDefinition and FlatStatDefinition - and
                // ConfigResourcesTest.definitionType is where that is read the same way.
                .map(definition -> definition.getName() + "="
                        + (definition instanceof dev.matswuuu.simulator.stat.config.FlatStatDefinition
                        ? FlatStat.TYPE : "percent"))
                .sorted()
                .toList();
        assertEquals(List.of("BEE_ATTACK=flat", "RED_POLLEN=flat"), declared,
                "both names are declared flat in simulator.stat, which is the whole reason the "
                        + "monolith's PercentageStat would have been dropped");

        for (Stat buff : heat.getBuffs()) {
            assertInstanceOf(FlatStat.class, buff,
                    buff.getName() + " is a PercentStat. Stat.canMerge compares getClass(), so a "
                            + "PercentStat for a flat-declared stat is silently dropped and the "
                            + "effect starts, stacks and expires granting nothing at all.");
        }

        for (Stat buff : FlameHeatProperties.defaultBuffs()) {
            assertInstanceOf(FlatStat.class, buff,
                    "and the same for the Java default, which is what actually ran: the monolith "
                            + "shipped flame.yml's buffs block COMMENTED OUT.");
            assertNotEqualsStatName(buff);
        }
    }

    private static void assertNotEqualsStatName(Stat buff) {
        assertTrue(buff.getName() != null && !buff.getName().isBlank(),
                "every default buff must carry a name, because that name is the container's map key "
                        + "and the only thing Stat.canMerge matches on");
    }

    /**
     * The percentages this slice did <b>not</b> retype, so the absence is a fact.
     *
     * <p>The two conversion steps are read as bare multipliers by {@code PollenManager}'s chain —
     * {@code honey += pollen * getStatValue(INSTANT_FLAME_CONVERSION)} — and are declared
     * {@code percent}, which is what the monolith called them. Applying this platform's
     * {@code 1 + value} convention to either would convert two and a half times as much.
     */
    @Test
    void theTwoConversionStepsStayPercentBecauseTheChainReadsThemBare() {
        for (String name : List.of(BeeStatNames.instantConversion(PollenColor.FLAME),
                BeeStatNames.instantConversion(PollenColor.BUBBLE))) {
            assertTrue(BeeStatNames.allRequired().contains(name),
                    name + " must be in allRequired(), or a boot that dropped it would fail inside "
                            + "the sweep rather than at startup");
            var definition = BssTestConfigs.statConfig().get().getStats().stream()
                    .filter(candidate -> candidate.getName().equals(name))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(name + " is not declared in simulator.stat"));
            assertInstanceOf(dev.matswuuu.simulator.stat.config.PercentStatDefinition.class, definition,
                    name + " is `percent` and PollenManager multiplies by it RAW, so it must stay so "
                            + "- applying this platform's `1 + value` convention to it would convert "
                            + "two and a half times as much");
        }
    }

    // ------------------------------------------------------------------ the passive correction

    /**
     * {@code configs/bee.yml} carries exactly the four passive entries the monolith's
     * {@code beeType.yml} did, and no fifth.
     *
     * <p>This is the correction the whole slice rests on. {@code BssBeeType}'s javadoc and
     * {@code configs/bee.yml}'s header both used to say the key was "present in NO entry of its own
     * beeType.yml", and it is present in four:
     * {@code bubble} and {@code diamond} carry {@code GATHERING_BUBBLE}, {@code fire} and
     * {@code demon} carry {@code GATHERING_FLAME}. Without them neither subsystem has a gate and
     * neither has a producer.
     *
     * <p>Both directions are asserted, because either half alone would pass with three of the four
     * missing or with a fifth invented.
     */
    @Test
    void exactlyFourShippedBeeTypesCarryAPassiveAndTheyAreTheMonolithsFour() {
        Map<String, List<PassiveAbility>> carriers =
                BssTestConfigs.beeTypeConfig().get().getBeeTypes().stream()
                        .filter(type -> !type.getPassives().isEmpty())
                        .collect(java.util.stream.Collectors.toMap(
                                type -> type.getName(),
                                type -> type.getPassives().stream()
                                        .sorted(Comparator.comparing(PassiveAbility::name)).toList(),
                                (a, b) -> a,
                                java.util.TreeMap::new));

        assertEquals(Map.of(
                "bubble", List.of(PassiveAbility.GATHERING_BUBBLE),
                "demon", List.of(PassiveAbility.GATHERING_FLAME),
                "diamond", List.of(PassiveAbility.GATHERING_BUBBLE),
                "fire", List.of(PassiveAbility.GATHERING_FLAME)), carriers,
                "the monolith's beeType.yml declares passives in exactly four places, and they are "
                        + "the only producers either subsystem ever had. Thirty-three of the "
                        + "thirty-seven entries declare nothing, exactly as the monolith's emptySet() "
                        + "said they would.");

        // And the other direction: nothing in configs/modifier.yml's passive vocabulary was promoted
        // into a BEE type by accident. GATHERING_WALK and GOO_FOOTSTEP exist as modifier ids and
        // must not appear here - they are the PLAYER's passives, granted by a modifier, and reading
        // them off a bee would be a different subsystem entirely.
        for (List<PassiveAbility> passives : carriers.values()) {
            assertFalse(passives.contains(PassiveAbility.GATHERING_WALK),
                    "GATHERING_WALK is a modifier-granted PLAYER passive, not a bee type's, and "
                            + "BssBeeType holds bee types");
            assertFalse(passives.contains(PassiveAbility.GOO_FOOTSTEP),
                    "and GOO_FOOTSTEP is the same");
        }
    }

    /**
     * The ids are {@link PassiveAbility} constants, and a spelling that matches none of them is a
     * bind failure.
     *
     * <p><b>This test used to assert the opposite</b> — it was called
     * {@code thePassiveIdsAreOpaqueStringsAndNotAnEnum} and checked {@code instanceof String} with
     * the stated reason that "nothing in this repository could have bound an enum to it even by
     * accident". That reason died with the passive slice: {@code PassiveAbility} now exists with all
     * six of the monolith's constants, {@link BssBeeType#getPassives()} is a {@code List<PassiveAbility>},
     * and {@link dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener#GATHERING_FLAME} is the
     * constant. So the assertion is replaced rather than deleted, and it is replaced by something
     * <b>strictly stronger</b>, which is the only licence for touching a sibling slice's design test:
     *
     * <ul>
     *   <li>the old test proved the field's Java type was {@code String}, which is a claim about the
     *       declaration and would survive a config that bound an id matching no constant;</li>
     *   <li>the new test proves the shipped YAML resolves to the <em>constants</em>, <b>and</b> that
     *       an id matching no constant is rejected by the same mapper the boot uses. The second half
     *       is the claim the string version could not make at all: it is the difference between a
     *       passive that silently never fires and a {@code reload()} failure naming the prefix —
     *       the same defect class {@code ConfigResourcesTest} exists for on the stat side.</li>
     * </ul>
     */
    @Test
    void thePassiveIdsResolveToConstantsAndAnUnknownOneIsABindFailure() {
        var type = BssTestConfigs.beeTypeConfig().get().requireByName("fire");

        assertEquals(List.of(dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener.GATHERING_FLAME),
                type.getPassives(),
                "configs/bee.yml writes GATHERING_FLAME on `fire`, and Jackson resolves a bare "
                        + "YAML string to the constant of that name. The listener's gate is the "
                        + "same object, not a copy of its name.");
        assertSame(PassiveAbility.GATHERING_FLAME, type.getPassives().getFirst(),
                "and it is the CONSTANT, not a String that happens to equal its name - which is the "
                        + "whole difference between a typo being a boot failure and a typo being a "
                        + "bee species whose flame never spawns");

        // The negative half, through the same mapper ConfigResourcesTest boots the config with. A
        // plain `List<String>` would have bound this without complaint.
        assertThrows(RuntimeException.class,
                () -> ConfigResourcesTest.platformConfigMapper().convertValue(
                        Map.of("name", "fire", "color", "RED", "rarity", "COMMON",
                                "gatherAmount", 2, "productionAmount", 20, "damage", 1,
                                "passives", List.of("GATHERING_FAMME")),
                        BssBeeType.class),
                "an id matching no PassiveAbility constant must not bind. As a List<String> this "
                        + "bound silently, and `fire` would have been a species that displayed a "
                        + "passive in no tooltip and spawned no flame at all.");
    }

    // ------------------------------------------------------------------ readers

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

    /** The concatenated source of every file in one of the two packages. */
    private static String readAll(String packageName) {
        String directory = "src/main/java/dev/matswuuu/simulator/beeswarm/" + packageName;
        StringBuilder text = new StringBuilder();
        for (String fileName : fileNamesIn(directory)) {
            text.append(read(directory, fileName)).append('\n');
        }
        return text.toString();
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
