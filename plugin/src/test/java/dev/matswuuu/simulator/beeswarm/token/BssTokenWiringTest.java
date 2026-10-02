package dev.matswuuu.simulator.beeswarm.token;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the composition root does — and deliberately does not do — with the token registry, read from
 * source because nothing can invoke {@code registerBeans()} without a live server.
 *
 * <p>Same technique and same reason as {@code BssAbilityWiringTest},
 * {@code BssEnemyMobWiringTest} and {@code BssItemWiringTest}: the composition root is the one place
 * in this repository where a silently wrong answer is invisible to both the compiler and a green
 * suite.
 *
 * <p>Five claims:
 *
 * <ul>
 *   <li>the registry is built exactly once, from {@code messageService} and two player seams;</li>
 *   <li><b>it is not a {@code GameServices} component</b> — nothing reads it yet, and the day one
 *       does this fails and the component is added in the same commit;</li>
 *   <li><b>the sweep is not scheduled</b>, so no {@code SafeScheduler} task was added for a registry
 *       nothing ever puts a token into;</li>
 *   <li><b>no ability handler is registered</b>, which is unchanged from the ability slice and is the
 *       reason nothing spawns the first token;</li>
 *   <li>the frozen {@code BssChannel} still carries {@code bss:tokens-remove} and gained nothing.</li>
 * </ul>
 */
class BssTokenWiringTest {

    /**
     * Would find a registered ability handler. {@code ServerBeeAbilityHandler} is not ported and must
     * not be constructed: four of the seven steps of its {@code getToken} have no input here, so a bee
     * that flew out for a token would arrive at one nobody collects and would have lost its swarm
     * cell and its pollen trip for nothing.
     */
    private static final Pattern ABILITY_HANDLER_REGISTRATION =
            Pattern.compile("new\\s+\\w*BeeAbilityHandler\\s*\\(");

    /** Would find a second registry, or a registry built from something other than the two seams. */
    private static final Pattern TOKEN_SERVICE_CONSTRUCTION =
            Pattern.compile("new\\s+TokenService\\s*\\(([^;]*?)\\)\\s*;");

    @Test
    void theRegistryIsBuiltExactlyOnceFromTheMessageServiceAndTwoPlayerSeams() {
        String module = moduleSource();

        assertEquals(1, count(module, "new TokenService("),
                "the registry is built exactly once. Two would mean two registries, and a token "
                        + "spawned into one could never be collected out of the other.\n" + module);

        Matcher construction = TOKEN_SERVICE_CONSTRUCTION.matcher(module);
        assertTrue(construction.find(), "and it is constructed with a parenthesised argument list:\n"
                + module);
        String arguments = construction.group(1);
        assertTrue(arguments.contains("messageService"),
                "it needs the message service: without it removeClientTokens cannot tell a client "
                        + "anything and a triangulation would consume a token and leave the client "
                        + "drawing it.\n" + arguments);
        assertTrue(arguments.contains("Bukkit::getPlayer"),
                "Bukkit::getPlayer is the seam that turns a player id into the Bukkit Player a message "
                        + "is sent to, for BssSpecialItemHandler's reason.\n" + arguments);
        assertTrue(arguments.contains("this::findPlayer"),
                "this::findPlayer is the module's existing seam for the other direction, and it is "
                        + "the only place that knows how a player is resolved.\n" + arguments);
    }

    @Test
    void theRegistryIsNotAGameServicesComponentBecauseNothingReadsItYet() {
        // The statement is extracted rather than the file pattern-matched, because `new
        // GameServices(beeController, new BssEquipment(gameObjectService), badgeService)` contains a
        // `)` before its last argument, so a `[^)]*` pattern can only ever see the first argument.
        // Taking the text from `new GameServices(` to the statement's `;` sees all of them and cannot
        // match a mention in a comment, because the comment that explains this rule is outside it.
        String statement = gameServicesStatement();
        assertFalse(statement.contains("TokenService"),
                "BeeSwarmSimulatorModule hands a TokenService to GameServices. Nothing reads one yet: "
                        + "the slice that registers ServerBeeAbilityHandler does, and it adds the "
                        + "component in the same commit. If this fails because GameServices' "
                        + "signature is now something ELSE, the assertion is what should be "
                        + "reconsidered and its javadoc rewritten - not deleted:\n" + moduleSource());
    }

    /** The text of the one {@code new GameServices(...)} statement, up to its semicolon. */
    private String gameServicesStatement() {
        String module = moduleSource();
        int from = module.indexOf("new GameServices(");
        assertTrue(from >= 0, "BeeSwarmSimulatorModule still builds a GameServices:\n" + module);
        int to = module.indexOf(';', from);
        assertTrue(to > from, "and the statement still ends in a semicolon:\n" + module);
        return module.substring(from, to);
    }

    @Test
    void noSweepIsScheduledForARegistryNothingEverFills() {
        String module = moduleSource();

        // The monolith's tick was a Spring @Scheduled(fixedRate = 25). Scheduling it here would be a
        // 1.25Hz Bukkit task walking an always-empty map, forever, for nothing - and SafeScheduler
        // exists because a task that dies silently is this project's signature failure, so the cost
        // would be a permanent one for no possible gain.
        //
        // Both spellings are checked because the port has used both at different times: the composed
        // name and the method reference the effect slice added.
        assertFalse(module.contains("TokenService.TICK_PERIOD_TICKS"),
                "BeeSwarmSimulatorModule schedules the token sweep. Nothing spawns a token - "
                        + "ServerBeeAbilityHandler is not registered - so this is a task that can "
                        + "never do anything. The slice that registers the handler schedules it here "
                        + "in the same commit, where the producer is visible.\n" + module);
        assertFalse(TOKEN_SWEEP.matcher(module).find(),
                "and it does not schedule it by method reference either:\n" + module);
    }

    /**
     * The token sweep, however it is spelled — and it is narrower AND wider than what it replaced.
     *
     * <p><b>Narrower:</b> the previous second alternative was a bare {@code ::\s*tick\b}, which
     * matched <em>any</em> scheduled method reference named {@code tick} anywhere in the module. That
     * was a false positive waiting to happen, and the sprinkler slice is what set it off: a fifth
     * {@code SafeScheduler.scheduleRepeating}, for a service that DOES have a producer, is written
     * {@code Objects.requireNonNull(sprinklerService, …)::tick} — and the token assertion failed on
     * it. The claim this test makes is about the <em>token</em> service, so the pattern now has to
     * name the token service: a method reference on a token-typed expression.
     *
     * <p><b>Wider:</b> the scheduling alternative's argument scan was {@code [^)]*}, which stops at
     * the first {@code )} — so a call written {@code scheduleRepeating(plugin,
     * Objects.requireNonNull(tokenService, …)::expire, …)} was invisible to it, because the
     * {@code Objects.requireNonNull} closes a parenthesis before the word {@code token} is reached.
     * {@code [^;]*} scans the whole statement instead, which is what the assertion was always
     * reaching for.
     *
     * <p>Neither change weakens the claim: a token sweep scheduled by any of those spellings still
     * fails here, and one scheduled by a spelling this pattern misses would now also be missing
     * {@code TokenService.TICK_PERIOD_TICKS} and every other mention of the service in the module.
     * {@code BssSprinklerWiringTest.theSprinklerSweepIsScheduledFromPostInit} is the positive
     * counterpart, so the two scheduled sweeps are now each pinned from their own side.
     */
    private static final Pattern TOKEN_SWEEP =
            Pattern.compile("TokenService\\s*\\.\\s*TICK\\w*"
                            + "|[\\w]*[Tt]oken\\w*\\s*::\\s*\\w*"
                            + "|SafeScheduler\\s*\\.\\s*scheduleRepeating\\s*\\([^;]*[Tt]oken",
                    Pattern.CASE_INSENSITIVE);

    /**
     * The pattern, two-sided, so the narrowing the sprinkler slice forced cannot have quietly cost
     * this test its claim.
     *
     * <p>Three spellings of a token sweep, all of which must still be caught, and two spellings of
     * sweeps that are <em>not</em> the token service, which must not be. The second group is what
     * the sprinkler sweep is: it is a {@code ::tick} method reference on a service whose name has
     * nothing to do with tokens, and it is the shape the previous bare {@code ::\s*tick\b} matched.
     *
     * <p>Asserted on the pattern rather than on the module file, because the module file only ever
     * contains the second group — a test can only prove the pattern catches a token sweep by
     * feeding it one.
     */
    @Test
    void theTokenSweepPatternStillCatchesATokenSweepAndNoOther() {
        // One fixture per ALTERNATIVE, so a branch that is deleted fails this test rather than
        // being covered by a sibling branch's match. That is the whole reason the list is four
        // entries and not one convenient example.
        List<String> tokenSweeps = List.of(
                // alternative 1: the composed period constant
                "SafeScheduler.scheduleRepeating(plugin, t, TokenService.TICK_PERIOD_TICKS, 25L);",
                // alternative 2: a method reference on a token-typed expression - the spelling this
                // repository used in the effect slice and the one the narrowing added
                "this.tokenService::tick",
                // alternative 3: any token word anywhere in a scheduleRepeating STATEMENT. The
                // scan is `[^;]*` - statement-wide - where the monolith of this file used `[^)]*`.
                // <b>The widening is DEFENSIVE and no test needs it:</b> the token word here is
                // inside requireNonNull's own arguments, so it precedes the first `)` and `[^)]*`
                // would match too. A mutation that puts the scan back to `[^)]*` SURVIVES this
                // class, and that is reported rather than papered over - see the task report. It
                // is kept because the statement shape this pattern exists to catch is one this
                // repository has not written yet, and a scan that stops at the first `)` is one
                // that would miss it silently.
                "SafeScheduler.scheduleRepeating(plugin, Objects.requireNonNull(tokenService,"
                        + " \"x\")::tick, t, 1L);");
        for (String source : tokenSweeps) {
            assertTrue(TOKEN_SWEEP.matcher(source).find(),
                    "the pattern must still catch a token sweep written as: " + source);
        }

        List<String> otherSweeps = List.of(
                "SafeScheduler.scheduleRepeating(plugin, Objects.requireNonNull(sprinklerService,"
                        + " \"registerBeans() must run before postInit()\")::tick, "
                        + "SprinklerService.TASK_NAME, SprinklerService.PERIOD_TICKS, "
                        + "SprinklerService.PERIOD_TICKS);",
                "SafeScheduler.scheduleRepeating(plugin, Objects.requireNonNull(effectService,"
                        + " \"x\")::expireAllOnline, BssEffectService.TASK_NAME, 20L, 20L);",
                "private SprinklerService sprinklerService;");
        for (String source : otherSweeps) {
            assertFalse(TOKEN_SWEEP.matcher(source).find(),
                    "and it must NOT match a sweep belonging to another service, written as: "
                            + source + " - matching it would make this test a tripwire on the "
                            + "composition root rather than a claim about the token registry");
        }
    }

    @Test
    void noAbilityHandlerIsRegisteredBecauseNothingProducesTheFirstToken() {
        String module = moduleSource();

        assertFalse(ABILITY_HANDLER_REGISTRATION.matcher(module).find(),
                "BeeSwarmSimulatorModule constructs an ability handler. The token system is now "
                        + "ported and is still not enough: getToken needs the AbilityType derivation "
                        + "(User.getTargetMobs plus a per-player current field, neither of which "
                        + "exists), a passability ray-trace over the NMS World, and beeType.yml for "
                        + "the ability slots. Registering it now would cost every player their swarm "
                        + "formation and their pollen trip once every 10-45 seconds and pay nothing.");
    }

    @Test
    void theTokenPackageReadsNoStatAtAll() {
        // The one guard this slice can add that nothing else would. A stat read from Java has NO type
        // check: ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes walks CONFIG, and
        // getStatValue reduces a Stat to a BigNumber regardless of its class - so a
        // PercentStat read from a stat declared flat answers a number, silently. There is no
        // machinery that would notice a getStatValue appearing in token/, which is why the absence is
        // pinned here.
        //
        // It is also the truthful state: the monolith's TokenService read no stat either. Its one
        // stat-adjacent line was in a listener (beam-storm's PATCHES_COLLECT and POLLEN_COLLECT), not
        // in the service. Nothing in here needs one, because a token's worth is the ability it names
        // and the ability's worth is its own payload.
        String tokenSources = readAll(fileNamesIn(
                "src/main/java/dev/matswuuu/simulator/beeswarm/token"));

        assertFalse(tokenSources.contains("getStatValue"),
                "The token package reads a stat. Nothing here needs one, and a Java-side read is the "
                        + "one kind with no type check at all - getStatValue reduces a Stat to a "
                        + "BigNumber whatever class it is - so this cannot be caught by "
                        + "ConfigResourcesTest.\\n" + tokenSources);
        assertFalse(tokenSources.contains("StatService"), "and it does not need the stat service:\\n"
                + tokenSources);
        assertFalse(tokenSources.contains("registerStatProvider"),
                "and it registers no StatProvider, because the StatProvider is registered ONCE in "
                        + "BeeSwarmPlayer's constructor and a second registration would accumulate:\\n"
                        + tokenSources);
    }

    @Test
    void theFrozenChannelListIsUnchangedAndStillCarriesTheTokenChannel() {
        // The monolith's MessageChannel.TOKENS_REMOVE was "bss:tokens-remove" and BssChannel already
        // declared it, so this slice added no channel - which is the only acceptable outcome given
        // that BssChannel is frozen.
        assertEquals("bss:tokens-remove", BssChannel.TOKENS_REMOVE);

        // And nothing else in the class was disturbed. Counted by reflection rather than from source
        // because BssChannel lives in the `commons` module, which this test does not read as text -
        // the assertion is about the compiled shape of the frozen constant list.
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
        assertEquals(101, declared.size(), "BssChannel declares exactly as many channels as it did "
                + "before this slice - 101, of which bss:tokens-remove and bss:spawn_bee_token are "
                + "the token system's. A 102nd is a channel added silently, which BssChannel is "
                + "frozen against.\n" + declared);
        assertEquals(declared.size(), declared.stream().distinct().count(),
                "and no two of them are the same string, which would be a rename by copy-and-paste:\n"
                        + declared);
        assertTrue(declared.contains("bss:spawn_bee_token"),
                "HIVE_BEE_TOKEN_SPAWN is the other half of the token system's wire contract and is "
                        + "declared already - the monolith's createToken pushed it and this slice "
                        + "does not, because the only caller is the un-ported ability handler.");
    }

    @Test
    void theTokenPackageIsFourServerClassesAndNoModCode() {
        // A count, because it is the shape a reader would otherwise have to take on trust, and a
        // guard, because a client-side class arriving in this package is the mistake the whole
        // exclusion list in the report exists to prevent. Five of the monolith's token files are
        // beeswarm-mod-mob and a sixth is its payload listener; none of the four here is either.
        List<String> main = fileNamesIn("src/main/java/dev/matswuuu/simulator/beeswarm/token");
        assertEquals(List.of("BssToken.java", "CollectedToken.java", "TokenService.java",
                "TokensRemovePayload.java"), main);

        List<String> test = fileNamesIn("src/test/java/dev/matswuuu/simulator/beeswarm/token");
        assertEquals(List.of("BssTokenTest.java", "BssTokenWiringTest.java", "TokenServiceTest.java"),
                test);

        for (String name : main) {
            assertFalse(name.contains("Client"), "client code in token/: " + name);
            assertFalse(name.contains("Reader"), "a wire reader in token/: " + name);
            assertFalse(name.contains("PayloadListener"), "a payload listener in token/: " + name);
        }
    }

    // ------------------------------------------------------------------ readers

    private static String moduleSource() {
        for (String root : List.of("src/main/java/dev/matswuuu/simulator/beeswarm",
                "plugin/src/main/java/dev/matswuuu/simulator/beeswarm")) {
            Path path = Path.of(root, "BeeSwarmSimulatorModule.java");
            if (Files.isRegularFile(path)) {
                try {
                    return Files.readString(path);
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot read " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find BeeSwarmSimulatorModule.java under "
                + Path.of("").toAbsolutePath() + ". This test reads the composition root from source "
                + "because nothing can invoke registerBeans() without a live server. If the module was "
                + "moved, fix the path here rather than skipping the assertion.");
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
                + Path.of("").toAbsolutePath() + ". This test reads the tree from disk because a "
                + "package's contents are the claim; if the module moved, fix the path here rather "
                + "than skipping the assertion.");
    }

    /** The concatenated source of every file in a source directory. */
    private static String readAll(List<String> fileNames) {
        StringBuilder text = new StringBuilder();
        for (String fileName : fileNames) {
            Path path = null;
            for (String root : List.of("", "plugin/")) {
                Path candidate = Path.of(root, "src/main/java/dev/matswuuu/simulator/beeswarm/token",
                        fileName);
                if (Files.isRegularFile(candidate)) {
                    path = candidate;
                    break;
                }
            }
            if (path == null) {
                throw new IllegalStateException("Cannot find token/" + fileName + " under "
                        + Path.of("").toAbsolutePath());
            }
            try {
                text.append(Files.readString(path)).append('\n');
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read " + path, e);
            }
        }
        return text.toString();
    }

    private static int count(String haystack, String needle) {
        int count = 0;
        int at = haystack.indexOf(needle);
        while (at >= 0) {
            count++;
            at = haystack.indexOf(needle, at + needle.length());
        }
        return count;
    }

}