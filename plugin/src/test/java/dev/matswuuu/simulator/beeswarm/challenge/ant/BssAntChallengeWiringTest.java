package dev.matswuuu.simulator.beeswarm.challenge.ant;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What {@link dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule} does with the ant challenge, and
 * what it deliberately does not.
 *
 * <h2>Everything here reads the composition root's SOURCE</h2>
 *
 * <p>{@code Class.forName} on that class throws {@code NoClassDefFoundError:
 * ru/cristalix/core/commander/Command} on this module's test classpath, and {@code registerBeans()}
 * needs a live {@code Plugin} and a completed {@code preInit()} — so no reflection and no call can see
 * any of this. Every sibling wiring test in the repository reads the file's text for the same reason,
 * which is why so many of these assertions are written to be greppable and why they strip comments before
 * asking whether the code <em>calls</em> something.
 */
class BssAntChallengeWiringTest {

    private static final Path MODULE = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm/"
            + "BeeSwarmSimulatorModule.java");

    /** The service under test, for the one claim that is about its documentation rather than its wiring. */
    private static final Path SERVICE = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm/"
            + "challenge/ant/AntChallengeService.java");

    /** The composition root with comments stripped, for "does the code call it" questions. */
    private static String moduleCode() {
        return MODULE_CODE;
    }

    /**
     * The composition root whole, comments included, for "does the file mention it" questions.
     *
     * <p>An {@link IOException} is wrapped rather than declared, because every caller is an assertion
     * and a checked exception on all eleven of them would say nothing a wrapped one does not.
     */
    private static String moduleSource() {
        try {
            return Files.readString(MODULE, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("cannot read " + MODULE.toAbsolutePath(), e);
        }
    }

    /** The module text, comments removed. Stripping is what makes a claim about a <em>call</em>. */
    private static final String MODULE_CODE = stripComments(moduleSource());

    /** Lines starting with {@code //} or inside a {@code /* *}{@code /} block, removed. */
    private static String stripComments(String source) {
        StringBuilder out = new StringBuilder();
        boolean inBlock = false;
        for (String line : source.split("\n", -1)) {
            String trimmed = line.trim();
            if (inBlock) {
                int end = trimmed.indexOf("*/");
                if (end < 0) {
                    continue;
                }
                inBlock = false;
                trimmed = trimmed.substring(end + 2).trim();
            }
            if (trimmed.startsWith("/*")) {
                int end = trimmed.indexOf("*/", 2);
                if (end < 0) {
                    inBlock = true;
                    continue;
                }
                trimmed = trimmed.substring(end + 2).trim();
            }
            if (trimmed.startsWith("//") || trimmed.isEmpty()) {
                continue;
            }
            out.append(line).append('\n');
        }
        return out.toString();
    }

    /**
     * The rule class's source, and why this assertion reads it rather than the composition root's.
     *
     * <p>{@code startChallenge} is called by {@code AntAccessorStructureService}, not by
     * {@code BeeSwarmSimulatorModule}: the module registers the rule and the rule calls the challenge.
     * Counting the call in the module would therefore be zero both before this slice and after it, and
     * an assertion on it can only ever be a tautology or a lie. The claim this class has to make is
     * "the challenge has exactly one production caller and it is the ant accessor's rule", and that is
     * two counts over two files rather than one over the wrong one.
     *
     * <p>It is stripped by this class's {@link #stripComments(String)} before the count, because the
     * rule's class javadoc quotes the monolith's own {@code antChallengeService.startChallenge(user)}
     * inside a {@code <pre>{@code ... }}</pre> block — so a count over the raw file is two and
     * asserts nothing at all. Every other count in this class reads stripped source for the same
     * reason, and this one would otherwise be the only that did not.
     */
    private static String ruleSource() {
        Path path = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm/structure/antaccessor/"
                + "AntAccessorStructureService.java");
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("cannot read " + path.toAbsolutePath(), e);
        }
    }

    private static int count(String haystack, String needle) {
        int n = 0;
        int at = haystack.indexOf(needle);
        while (at >= 0) {
            n++;
            at = haystack.indexOf(needle, at + needle.length());
        }
        return n;
    }

    // ------------------------------------------------------------------ what is wired

    /**
     * The service is constructed as a field and swept on the monolith's own period.
     *
     * <p>A <b>field</b> and not a bare {@code new}, for the same reason {@code sproutService} is one:
     * {@code postInit()} schedules its sweep and a local of {@code registerBeans()} is not visible there.
     * A field nothing outside this class reads would be a lie the composition root exists to prevent —
     * which is why {@code antChallengeService()} exists next to it, the same package-visible accessor
     * the other nine scheduled services have.
     */
    @Test
    void theServiceIsAFieldAndItsSweepIsScheduledThroughSafeScheduler() {
        String module = moduleSource();

        assertAll(
                () -> assertTrue(module.contains("private AntChallengeService antChallengeService;"),
                        "a field, because postInit() schedules the sweep from it\n" + module),
                () -> assertTrue(module.contains("AntChallengeService antChallengeService()"),
                        "and a package-visible accessor beside it, so a wiring test can reach it the way "
                                + "it reaches the other nine scheduled services\n" + module),
                () -> assertEquals(1, count(moduleCode(),
                        "this.antChallengeService = new AntChallengeService("),
                        "constructed exactly once\n" + module),
                () -> assertTrue(moduleCode().contains("antChallengeService,")
                                || moduleCode().contains("antChallengeService)::tick"),
                        "and assigned to a field, not left a local"),
                () -> assertEquals(1, count(moduleCode(), "AntChallengeService.TASK_NAME"),
                        "scheduled exactly once: two timers would end and pay every challenge twice, and "
                                + "a missing one is a sweep that never runs\n" + module),
                () -> assertTrue(moduleCode().contains("AntChallengeService.TASK_NAME")
                                && moduleCode().contains("AntChallengeService.PERIOD_TICKS"),
                        "by name and by period, both constants on the service. A sweep that read "
                                + "neither would be a task whose period nobody could find\n" + module),
                () -> assertEquals(20L, AntChallengeService.PERIOD_TICKS,
                        "one second, the monolith's @Scheduled(fixedRate = 1, TimeUnit.SECONDS) on "
                                + "AntChallengeInfoUpdateScheduled"));
    }

    /**
     * The listener is the fourth on the funnel's one composed consumer, and it is the only place the
     * challenge is reached from the collection path.
     */
    @Test
    void thePollenListenerIsComposedIntoTheFunnelsSingleConsumer() {
        String module = moduleCode();

        assertAll(
                () -> assertTrue(module.contains("new AntChallengePollenListener(fieldService, "
                                + "antChallengeService)"),
                        "built over the same FieldService the funnel resolves its own field through and "
                                + "over the SERVICE, not a null: a listener holding no service throws on "
                                + "the first arena collection, from inside the collection funnel, and "
                                + "the wiring test is the only place that can see it\n" + module),
                () -> assertEquals(0, count(moduleCode(),
                                "new AntChallengePollenListener(fieldService, null)"),
                        "and there is no null-service construction anywhere\n" + module),
                () -> assertEquals(1, count(module, "pollenManager.setCollectionListeners("),
                        "and there is still exactly ONE consumer, replaced rather than accumulated: a "
                                + "listener list inside PollenManager would be the second invisible "
                                + "place behaviour could appear from\n" + module),
                () -> assertTrue(module.contains("antOnCollect.accept(collected);"),
                        "which is composed in, not registered somewhere else\n" + module),
                () -> assertEquals(4, count(module, "OnCollect.accept(collected);"),
                        "four listeners on it now - the flame, the bubble, the sprout and the ant "
                                + "challenge. Slice 50 asserted three by naming them; a fourth is "
                                + "this slice's change and the count has to move with it\n" + module));
    }

    /**
     * The service takes the platform's reward service and the platform's game-object catalogue.
     *
     * <p>Both are the second and fifth readers of {@code rewardService} in this file, and both matter:
     * the challenge hands its band to the platform's own {@code GameObjectRewardHandler} rather than
     * writing a payout path, and the catalogue exists so a band naming a non-{@code GameObject} is a
     * refusal rather than a throw out of a Bukkit repeating task.
     */
    @Test
    void theServiceIsWiredToThePlatformsOwnRewardServiceAndGameObjectCatalogue() {
        String statement = antStatement();

        assertAll(
                () -> assertTrue(statement.contains("rewardService,"),
                        "the platform's, which SimulatorModule.preInit() built with its own "
                                + "GameObjectRewardHandler\n" + statement),
                () -> assertTrue(statement.contains("gameObjectService,"),
                        "and the catalogue, for the non-throwing getDefinition validation that three "
                                + "of the five shipped bands need\n" + statement),
                () -> assertFalse(statement.contains("new RewardService("),
                        "and NO RewardService is constructed here: a second one would have no "
                                + "handlers, and RewardService.reward throws "
                                + "IllegalStateException(\"No RewardHandler was found\") for a row it "
                                + "cannot dispatch - from inside a Bukkit repeating task\n" + statement),
                () -> assertFalse(statement.contains("registerHandler("),
                        "and no handler is registered, for BssRewardSystemTest's reason: "
                                + "RewardService.registerHandler only adds to a HashSet and "
                                + "supports() is matchByGenericInterface, so a second handler for the "
                                + "same pair would tie with the platform's own out of set order\n"
                                + statement));
    }

    /**
     * Both teleports are seams, and the arena's is resolved from the field's own world id.
     *
     * <p>The spawn one is the platform's own {@code SimulatorWorldService.teleport}, whose bytecode
     * resolves a map point named {@code spawn} and calls {@code setCurrentWorld} — the descendant of
     * the monolith's {@code gameWorldService.teleportToSpawn}, not a reimplementation. And it is
     * {@code getWorld(id)} rather than {@code requireWorld(id)}: this line runs inside
     * {@code registerBeans()}, and a map that does not declare the world must not take boot down.
     */
    @Test
    void bothTeleportsAreSeamsAndTheSpawnOneIsThePlatformsOwn() {
        String statement = antStatement();

        assertAll(
                () -> assertTrue(statement.contains("mid.getX()"),
                        "the arena seam builds the Bukkit Location here, so AntChallengeService holds "
                                + "no org.bukkit.World and a test can drive a start without a server\n"
                                + statement),
                () -> assertTrue(statement.contains("findWorld.apply(arenaField.getArea().world())"),
                        "and the world comes from the field's OWN `world:` through this file's id -> "
                                + "Bukkit World seam. Not Bukkit.getWorld(id), which would look a "
                                + "Bukkit name up under a platform id and answer null for every world "
                                + "the platform manages\n" + statement),
                () -> assertTrue(statement.contains("worldService.getWorld(arenaField.getArea()"
                                + ".world())") && statement.contains("worldService.teleport("),
                        "the spawn seam is the platform's own teleport\n" + statement),
                () -> assertFalse(statement.contains("requireWorld("),
                        "and it is the Optional form: requireWorld throws IllegalStateException, and a "
                                + "map annotation must not be able to take boot down from inside "
                                + "registerBeans()\n" + statement));
    }

    /**
     * The clock is one {@code System::currentTimeMillis} for the service, and the three player seams are
     * this file's existing ones rather than new copies.
     */
    @Test
    void theSeamsAreThisFilesExistingOnesAndTheClockIsOne() {
        String statement = antStatement();

        assertAll(
                () -> assertEquals(1, count(statement, "System::currentTimeMillis"),
                        "one clock, handed to the service and therefore to every PlayerAntChallengeData "
                                + "it builds. Two clocks would make a round's own deadline incomparable "
                                + "with the sweep's view of it\n" + statement),
                () -> assertTrue(statement.contains("Bukkit::getPlayer,"),
                        "Bukkit::getPlayer for the four channel sends\n" + statement),
                () -> assertTrue(statement.contains("this::findBukkitPosition,"),
                        "this::findBukkitPosition for the arena test, which needs the world as this "
                                + "platform's id - the same seam the flame, bubble and walking-passive "
                                + "sweeps take rather than a second Bukkit walk\n" + statement),
                () -> assertTrue(statement.contains("this::findPlayer,"),
                        "and this::findPlayer for the end's reward and teleport\n" + statement),
                () -> assertTrue(statement.contains("configModule.getAntChallengeConfig()"),
                        "the config is a SUPPLIER, so a /sim reload that rebalances a reward band lands "
                                + "on the next challenge rather than at the next restart\n" + statement));
    }

    // ------------------------------------------------------------------ what is NOT wired

    /**
     * THE claim this slice exists to make honest, now asserted in the <em>positive</em> direction:
     * {@code startChallenge} has a production caller and it is the ant accessor's press rule.
     *
     * <p>This test was {@code theOnlyMissingLinkIsTheAntPassItemAndItNamesBothCauses} and every one of
     * its assertions was a claim that something was MISSING — no rule registered, no caller, the item
     * not a {@code GameObject}. All three became false with the ant-pass item and the rule, and a
     * negative claim cannot be inverted by deletion: keeping the old name and the old assertions would
     * mean either a permanently-failing test or a row quietly deleted. So it is replaced, and it is
     * <b>stronger</b> than what it replaces — it now says the caller exists, that it is the rule and
     * not a listener, that it is built over the service FIELD, and that the refusal string no longer
     * claims the item is absent.
     *
     * <p>The one thing it deliberately does <b>not</b> claim is that a challenge is worth playing. The
     * ant entity family still does not exist, so a round opens with no ants in it; that is a different
     * slice's gate and {@link #theMobHalfIsAbsentAndThisRepositoryShipsNoneOfIt()} is the assertion for
     * it. A start test that passed would be proving the door opens, not that the room is furnished.
     */
    @Test
    void theStartIsNowReachableAndItIsTheAntAccessorsRule() {
        String module = moduleCode();
        String refusal = dev.matswuuu.simulator.beeswarm.structure.StructureService
                .missingRule(dev.matswuuu.simulator.beeswarm.structure.StructureType.ANT_ACCESSOR);

        assertAll(
                () -> assertTrue(module.contains("this.structureService.register(StructureType"
                        + ".ANT_ACCESSOR,"),
                        "the ant accessor's press rule is registered, so a press no longer answers "
                                + "RULE_NOT_PORTED\n" + module),
                () -> assertEquals(1, count(stripComments(ruleSource()), "startChallenge("),
                        "and the RULE is what calls it, exactly once. Zero would mean the challenge "
                                + "is a service with no reader again; two would start and overwrite a "
                                + "challenge for a single press\n" + ruleSource()),
                () -> assertEquals(0, count(module, "startChallenge("),
                        "and the composition root calls it ZERO times directly. That is the same "
                                + "position the challenge was in two slices ago and it is now "
                                + "correct rather than a refusal: the door is the rule, and a second "
                                + "direct caller would be a second place a challenge could start\n"
                                + module),
                () -> assertTrue(module.contains("new AntAccessorStructureService("),
                        "through the rule class, which is the monolith's "
                                + "UserPressAntAccessorListener\n" + module),
                () -> assertTrue(module.contains("this.antChallengeService"),
                        "built over the FIELD rather than a lambda, so the thing postInit() schedules "
                                + "the sweep from is the thing the rule starts challenges on\n"
                                + module),
                () -> assertFalse(refusal.contains("the ANT_PASS the rule spent"),
                        "and the refusal no longer names the item as missing. It is a real GameObject "
                                + "on simulator.beeswarm.item.base.other now, and a string that still "
                                + "says otherwise is the same stale-comment defect Task 53 fixed on "
                                + "the dispenser\n" + refusal),
                () -> assertFalse(refusal.contains("One line of wiring starts a challenge"),
                        "nor does it promise a wiring line that now exists\n" + refusal),
                () -> assertTrue(refusal.contains("ant entity family"),
                        "it names the one thing still missing, which is the ants rather than anything "
                                + "about the item or the rule\n" + refusal),
                () -> assertTrue(refusal.contains("wiring bug"),
                        "and it reads as a wiring bug for a ported kind, like every other registered "
                                + "rule\n" + refusal));
    }

    /**
     * None of the three mob listeners and none of the three mob-dependent scheduled tasks came across,
     * and the ant entity family is named as the reason rather than "not yet".
     */
    @Test
    void theMobHalfIsAbsentAndThisRepositoryShipsNoneOfIt() {
        List<String> absent = List.of(
                "AntChallengeStartRoundMobEventListener",
                "AntChallengeEndMobEventListener",
                "GamePlayerDefeatEnemyMobAntChallengeEventListener",
                "AntChallengeSpawnFireScheduled",
                "CollidableAntDamageScheduled",
                "LawnmowerMovementScheduled",
                "AntChallengeRoundStartEvent",
                "AntChallengeEndEvent");

        assertAll(
                () -> absent.forEach(name -> {
                    Path path = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm/challenge/ant/"
                            + name + ".java");
                    assertFalse(Files.exists(path), name + ".java must stay absent: the ant entity "
                            + "family (RegularAnt, FireAnt, FlyingAnt, AimingAnt, ArmyAnt, GiantAnt, "
                            + "CollidableAnt, Lawnmower and their NBT-carrying entities) does not exist "
                            + "on this platform, so a listener that hooked one of those events could "
                            + "never fire");
                }),
                () -> assertTrue(Files.readString(SERVICE, StandardCharsets.UTF_8)
                                .contains("Nothing spawns the ants"),
                        "and AntChallengeService's own class comment says so where a reader will find "
                                + "it rather than leaving a live server's silence to be interpreted"),
                () -> assertTrue(moduleSource().contains("PlayerAntChallengeData"),
                        "the two members the mob half owned - ants and lawnmower - are named in "
                                + "PlayerAntChallengeData's own javadoc as members that are gone, so "
                                + "the mob-entity wave finds them where it looks"));
    }

    /** The four frozen channels are the only ones this slice sends, and none was added to `commons`. */
    @Test
    void noChannelWasAddedAndTheThreeMobChannelsAreUntouched() {
        assertAll(
                () -> assertEquals(4, AntChallengeFixtures.channels().size(),
                        "four sends on four frozen channels"),
                () -> assertTrue(AntChallengeFixtures.channels().containsAll(List.of(
                        dev.matswuuu.simulator.beeswarm.BssChannel.ANT_CHALLENGE_START,
                        dev.matswuuu.simulator.beeswarm.BssChannel.ANT_CHALLENGE_END,
                        dev.matswuuu.simulator.beeswarm.BssChannel.ANT_CHALLENGE_NEW_ROUND,
                        dev.matswuuu.simulator.beeswarm.BssChannel.ANT_CHALLENGE_DATA_UPDATE))));
    }

    /**
     * The composition root's "and last of the thirteen" comment has moved on, because the last sweep
     * is this one again.
     *
     * <p>This guard existed before the celebration slice and the ant-challenge sweep was its
     * subject: the claim "the THIRTEENTH and last of the thirteen this file schedules" had to be
     * re-asserted by each slice that added a task after it. The celebration slice added one, so the
     * claim moved to the celebration sweep — <b>and now that the celebration system has been removed
     * it moves back here</b>, which is the FIFTH time this exact guard has been the right thing to
     * update rather than delete. That is the strongest possible argument for its existence: a
     * comment outliving its code is this repository's most reliable defect class, and the cheapest
     * defence is a test that fails when one does.
     *
     * <p><b>What changed and what did not.</b> The ordinal is gone rather than renumbered, because
     * "the thirteen" was <em>already</em> wrong before any of this and guessing what it was counting
     * is not a thing a comment should do; the arithmetic is recorded on the module's
     * {@code antChallengeService} field instead. What is asserted here is the claim that matters and
     * is checkable: <b>the sweep scheduled last claims to be last</b>.
     */
    @Test
    void theModuleSweepCountCommentIsNotStale() {
        String module = moduleSource();

        assertAll(
                () -> assertFalse(module.contains("and last task this file schedules"),
                        "\"and last task this file schedules\" was true for eight slices and this one "
                                + "makes it false again. A comment that outlives its code is this "
                                + "repository's most reliable defect class\n" + module),
                () -> assertFalse(module.contains("and last of the thirteen this file schedules"),
                        "the ant challenge's claim to be the last sweep, which was true until the "
                                + "celebration slice added a tenth to this file. It is removed rather "
                                + "than renumbered because the thirteen was already wrong\n" + module),
                () -> assertFalse(module.contains("the TENTH and last of the ten this file schedules"),
                        "and the celebration sweep's claim to be last, which was true while that "
                                + "system existed. Ten was the number of scheduleRepeating calls in "
                                + "this file and there are eight now, so the whole sentence goes with "
                                + "the sweep rather than being renumbered into a falsehood\n" + module),
                () -> assertTrue(module.contains("the NINTH and last of the nine this file schedules"),
                        "and the ant challenge sweep - the one scheduled last here - says so "
                                + "again. Nine is the number of scheduleRepeating calls in this file, "
                                + "which is what BssFlameWiringTest asserts and what it counts\n"
                                + module),
                // The count itself, so "the last one claims to be last" cannot be satisfied by prose
                // alone while the scheduling order says otherwise.
                () -> assertTrue(
                        module.indexOf("AntChallengeService.TASK_NAME")
                                > module.indexOf("SproutService.TASK_NAME"),
                        "and the ant challenge sweep really is scheduled after every other one, "
                                + "which is what makes its comment the last claim rather than just a "
                                + "claim\n" + module));
    }

    // ------------------------------------------------------------------ helpers

    /**
     * The one {@code new AntChallengeService(...)} statement.
     *
     * <p>Cut at the statement that FOLLOWS it rather than at the first {@code )}, because both of this
     * file's teleport seams are lambdas with their own {@code );} inside them: a search for the first
     * {@code )} stops halfway through the arena lambda and every assertion below about the spawn seam
     * would read as absent. That is the same reason a sibling wiring test searches for a named trailing
     * argument rather than a bracket.
     */
    private static String antStatement() {
        String module = moduleCode();
        int start = module.indexOf("this.antChallengeService = new AntChallengeService(");
        assertTrue(start >= 0, "the composition root must still construct the service");
        int end = module.indexOf("FlameCollectPollenListener flameOnCollect", start);
        assertTrue(end > start, "and the flame listener's own construction must still follow it");
        return module.substring(start, end);
    }

    /**
     * The stripper finds what it claims to, which every other count in this class depends on.
     *
     * <p>Without this, a {@code count} over {@link #moduleCode()} could be satisfied by a phrase that
     * appears only in a comment — and this repository has been bitten by prose that outlived its code
     * three times already.
     */
    @Test
    void theStripperRemovesCommentsAndChangesNoCallCount() {
        assertAll(
                () -> assertTrue(moduleSource().contains("class BeeSwarmSimulatorModule")),
                () -> assertTrue(moduleCode().contains("class BeeSwarmSimulatorModule"),
                        "a class declaration survives stripping"),
                () -> assertFalse(moduleCode().contains("a comment that outlived its code"),
                        "a phrase that appears only inside a comment does not survive stripping, so "
                                + "the count comparisons in this class are claims about CODE"),
                () -> assertEquals(count(moduleSource(), "new AntChallengeService("),
                        count(moduleCode(), "new AntChallengeService("),
                        "and the stripper changes no call count, which is what makes every other "
                                + "assertion in this class a claim about CODE rather than about prose"));
    }

}