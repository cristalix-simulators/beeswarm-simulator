package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * <b>The one boot-ordering invariant of the composition root: {@code registerBeans()} runs before
 * {@code postInit()}.</b>
 *
 * <p>This was recorded as untestable, because the obvious proof — call {@code init()} and watch —
 * needs a live Bukkit server and a completed {@code preInit()}. That conclusion was reached before
 * this repository had a pattern that works, and it was reached about a claim that is entirely
 * visible in the source. {@code BssBoosterWiringTest}, {@code BssTokenWiringTest},
 * {@code BssSprinklerWiringTest} and {@code BssFieldWiringTest} all read
 * {@link BssItemWiringTest#readSource(String)} and assert on it; this class is that pattern applied
 * to the ordering itself rather than to one service's slice of it.
 *
 * <h2>Why the invariant needs a test at all</h2>
 *
 * <p>{@code postInit()} schedules ten tasks and starts the bee tick, and every one of them reads a
 * service field this class assigns in {@code registerBeans()}. Nothing about that is enforced: move
 * an assignment down into {@code postInit()} and the module still compiles, every other test in the
 * repository still passes, and the server boots to a {@link NullPointerException} on the enable
 * path or — worse, because it is swallowed — to a task that dies on its first tick. The
 * {@code requireNonNull} guards are the runtime defence, and their own message
 * (<em>"registerBeans() must run before postInit()"</em>) is a claim about this ordering, so this
 * class is what keeps <b>the guards themselves</b> honest: that each one names a field
 * {@code registerBeans()} really builds, that none is built where the guard can see it, and that
 * every scheduled task has one.
 *
 * <h2>Why the source is stripped of comments before anything is matched</h2>
 *
 * <p>This repository keeps long, load-bearing prose in these files, and this file's own method
 * comments discuss {@code registerBeans()}, {@code postInit()} and {@code requireNonNull} at
 * length. Matching against raw source would let a <em>comment</em> satisfy an assertion about
 * <em>code</em> — the failure mode {@link BssTokenWiringTest} records when it notes that a widened
 * scan was kept "because the token word here is inside requireNonNull's own arguments". So
 * {@link #code()} removes line comments and block comments — the two delimiters named in
 * {@link #stripComments(String)} — while leaving string literals intact, and every assertion below
 * runs on that.
 *
 * <p>It also removes a recorded trap: a bare {@code ::\s*tick\b} pattern once matched <em>any</em>
 * scheduled {@code ::tick} and fired on correctly-wired new code, because it was matching a method
 * reference rather than a wiring shape. Nothing here matches {@code ::tick}. Every pattern is keyed
 * on the guard's field name or on the guard message, which is what makes a claim about the wiring
 * rather than a tripwire on the composition root — and
 * {@link #theseChecksCatchABrokenWiringAndIgnoreACorrectOne()} pins that difference in both
 * directions, so the claim is checkable rather than asserted.
 *
 * <h2>What this is not</h2>
 *
 * <p>It does not assert that {@code SimulatorModule} calls the hooks in this order. That is
 * platform behaviour, it is recorded in {@code AGENTS.md}, and it is {@code super}'s business; this
 * class only asserts what <em>this</em> file does about it.
 */
class BeeSwarmModuleBootOrderTest {

    private static final String MODULE = "BeeSwarmSimulatorModule.java";
    private static final String REGISTER_BEANS = "protected void registerBeans()";
    private static final String POST_INIT = "public void postInit()";

    /** The message every guard in {@code postInit()} carries, and the claim under test. */
    private static final String ORDERING_GUARD = "registerBeans() must run before postInit()";

    /** {@code Objects.requireNonNull(<field>, "<the ordering message>")} — the guard itself. */
    private static final Pattern ORDERING_GUARD_ON =
            Pattern.compile("Objects\\.requireNonNull\\(\\s*(\\w+)\\s*,\\s*\""
                    + Pattern.quote(ORDERING_GUARD) + "\"\\s*\\)");

/** Any guard at all, so a message that is not the ordering one can be counted against these. */
    private static final Pattern ANY_GUARD = Pattern.compile("Objects\\.requireNonNull\\s*\\(");

    /**
     * A field declaration on the composition root: {@code private <Type> <name>;} on one line.
     *
     * <p>This is how the tests below get the set of fields <em>without</em> asking {@code postInit()}
     * which ones it guards — asking it that is the mistake {@link #declaredFields()} exists to undo,
     * because a guard that has been deleted also takes its own field out of such a list, and a check
     * driven by that list then cannot see the deletion. Every declaration in this file is one line
     * with no initialiser, and a method declaration ends in {@code {} rather than {@code ;}, so the
     * trailing semicolon is what separates the two.
     */
    private static final Pattern FIELD_DECLARATION =
            Pattern.compile("(?m)^    private\\s+(?:final\\s+)?[\\w.]+(?:<[^>]*>)?\\s+(\\w+)\\s*;");

    private static final String SCHEDULE = "SafeScheduler.scheduleRepeating(";

    @Test
    void everyFieldPostInitGuardsIsBuiltInRegisterBeans() {
        String registerBeans = bodyOf(code(), REGISTER_BEANS);
        List<String> guarded = guardedFields(postInit());
        List<String> touched = fieldsPostInitTouches();

        assertFalse(touched.isEmpty(),
                "postInit() touches none of this class's own fields, so every assertion in this class "
                        + "is vacuous:\n" + code());

        for (String field : touched) {
            assertTrue(guarded.contains(field),
                    field + " is used in postInit() and is not guarded with \"" + ORDERING_GUARD
                            + "\". Bukkit permanently cancels a repeating task the first time it "
                            + "throws, so an unguarded one here is a subsystem that stops and says "
                            + "nothing:\n" + code());
            assertTrue(registerBeans.contains("this." + field + " ="),
                    field + " is guarded in postInit() with \"" + ORDERING_GUARD + "\", but "
                            + "registerBeans() never assigns this." + field + ". Either the guard's "
                            + "message is now false — in which case the ordering claim in this file "
                            + "is a lie — or the service is built somewhere the guard does not "
                            + "cover:\n" + code());
        }
    }

    /**
     * The mirror, and the one that stops the guards from being decoration: a field assigned inside
     * {@code postInit()} can never be null when the guard runs, so the guard would be a comment with
     * parentheses around it.
     */
    @Test
    void noGuardedFieldIsBuiltInsidePostInit() {
        String postInit = postInit();

        for (String field : guardedFields(postInit)) {
            assertFalse(postInit.contains("this." + field + " ="),
                    field + " is assigned in postInit() AND guarded with \"" + ORDERING_GUARD + "\" "
                            + "a few lines later. The guard can never fire, and the ordering it claims "
                            + "to enforce is not the ordering the file has — the service is built "
                            + "where it is used. Move the construction into registerBeans(), which is "
                            + "where the message says it belongs:\n" + code());
        }
    }

    /**
     * Every <em>mention</em>, not just the assignment. Once the guards are neutralised, a field
     * {@code postInit()} uses must not appear at all — so a task that dropped its guard
     * ({@code effectService::expireAllOnline}) fails here even though its own guard is the one thing
     * that would have noticed it going.
     *
     * <p>Driven by the fields {@code postInit()} <em>touches</em>, not by the ones it guards, and the
     * distinction is the whole reason this test exists: deleting a guard removes that field from the
     * guarded set, so a loop over the guards walks straight past the deletion. It is also why the
     * final assertion compares two derived counts rather than a literal — a correctly wired tenth
     * guarded task adds one to both sides and passes.
     */
    @Test
    void everyMentionOfOneOfThisClasssFieldsInPostInitIsInsideItsOwnGuard() {
        String postInit = postInit();
        int checked = 0;

        for (String field : fieldsPostInitTouches()) {
            // The defect first, the sanity check second: with a guard deleted there is nothing to
            // neutralise, and reporting that as the failure would name the wrong thing.
            assertFalse(mentionsAfterNeutralisingGuards(postInit, field),
                    field + " appears in postInit() outside its own requireNonNull guard. The guard "
                            + "is the only thing standing between a wiring mistake and a "
                            + "NullPointerException on the enable path — or, for a scheduled task, a "
                            + "NullPointerException inside SafeScheduler.guard on its first tick, "
                            + "which Bukkit answers by cancelling the task permanently and silently:\n"
                            + code());
            assertNotEquals(postInit,
                    postInit.replaceAll("Objects\\.requireNonNull\\(\\s*" + field + "\\s*,",
                            "Objects.requireNonNull(GUARDED,"),
                    "nothing to neutralise for " + field + ", so this loop proves nothing:\n" + code());
            checked++;
        }

        assertEquals(guardedFields(postInit).size(), checked,
                "postInit() touches " + checked + " of this class's fields and guards "
                        + guardedFields(postInit).size() + ". A field touched but not guarded is an "
                        + "unguarded dereference, and a field guarded but not touched is a guard "
                        + "whose message is no longer describing anything:\n" + code());
    }

    /**
     * Completeness over the scheduled work, and the claim that catches a task losing its guard
     * wholesale. {@link #everyMentionOfOneOfThisClasssFieldsInPostInitIsInsideItsOwnGuard} is what
     * covers it, because that test is driven by the fields rather than by the guards.
     */
    @Test
    void everyScheduledTaskInPostInitCarriesTheOrderingGuardInItsOwnStatement() {
        List<String> tasks = Arrays.stream(postInit().split(";"))
                .filter(statement -> statement.contains(SCHEDULE))
                .toList();

        assertFalse(tasks.isEmpty(),
                "postInit() schedules nothing through SafeScheduler, so this assertion is vacuous:\n"
                        + code());

        for (String task : tasks) {
            assertTrue(task.contains(ORDERING_GUARD),
                    "a SafeScheduler task in postInit() has no \"" + ORDERING_GUARD + "\" guard:\n"
                            + task.strip() + "\n\nBukkit permanently cancels a repeating task the "
                            + "first time it throws, with no warning, so an unguarded sweep here "
                            + "leaves its subsystem frozen at whatever it was when it died, and "
                            + "nothing says so.\n" + code());
        }
    }

    /**
     * The guards all say the same thing. A guard that lost the ordering message — {@code "not set"},
     * {@code "service"} — still compiles, still throws, and no longer names the ordering it exists
     * to enforce; {@code AGENTS.md} is what a reader falls back to when the message is unhelpful.
     * Counted against every guard rather than against a fixed number, so a correctly-wired task
     * added later does not need this file edited.
     */
    @Test
    void noGuardInPostInitUsesAMessageOtherThanTheOrderingOne() {
        String postInit = postInit();
        int all = count(ANY_GUARD, postInit);
        int ordering = count(ORDERING_GUARD_ON, postInit);

        assertTrue(all > 0, "postInit() holds no requireNonNull guard at all:\n" + code());
        assertEquals(all, ordering,
                "postInit() holds " + all + " requireNonNull guards but only " + ordering + " of them "
                        + "carry \"" + ORDERING_GUARD + "\". The rest throw on a miswiring without "
                        + "saying which ordering was broken:\n" + code());
    }

    /**
     * The patterns in both directions, as data.
     *
     * <p>The recorded failure this class exists partly to avoid is a source assertion that fires on
     * <em>correct</em> wiring, because it matched a method reference ({@code ::tick}) instead of a
     * wiring shape. The guard-message pattern cannot: it names the message, so a correctly guarded
     * new task matches and an unguarded one does not. A correctly wired tenth task is a new
     * {@code Objects.requireNonNull(newService, "<the ordering message>")::tick} plus a
     * {@code this.newService =} in {@code registerBeans()}, and every assertion above accepts it —
     * which a mutation run against this class confirmed: an eleventh guarded task with a
     * real construction in registerBeans() left every test here green.
     */
    @Test
    void theseChecksCatchABrokenWiringAndIgnoreACorrectOne() {
        String correctTask = "SafeScheduler.scheduleRepeating(plugin, Objects.requireNonNull("
                + "sprinklerService, \"" + ORDERING_GUARD + "\")::tick, "
                + "SprinklerService.TASK_NAME, 20L, 20L);";
        String guardDeletedTask = "SafeScheduler.scheduleRepeating(plugin, sprinklerService::tick, "
                + "SprinklerService.TASK_NAME, 20L, 20L);";

        // Must be IGNORED: the same task, correctly wired. This is the direction the earlier ::tick
        // pattern got wrong, and it is why nothing in this class matches ::tick.
        assertEquals(List.of("sprinklerService"), guardedFields(correctTask),
                "a correctly guarded task is matched and named, not flagged");
        assertFalse(mentionsAfterNeutralisingGuards(correctTask, "sprinklerService"),
                "and neutralising its guard leaves no mention behind, so "
                        + "everyMentionOfOneOfThisClasssFieldsInPostInitIsInsideItsOwnGuard cannot "
                        + "tell a "
                        + "correctly guarded task from an unguarded one — which would make it a "
                        + "tripwire on the composition root rather than a claim about it");

        // Must be CAUGHT: the same task with the guard deleted. The statement is untouched otherwise.
        assertEquals(List.of(), guardedFields(guardDeletedTask),
                "the pattern must still catch a sweep whose guard was deleted");
        assertTrue(mentionsAfterNeutralisingGuards(guardDeletedTask, "sprinklerService"),
                "and that is exactly what the strictness test is for: with no guard to neutralise, "
                        + "the field is still mentioned");
    }

    // --- the source ---

    /** The composition root with its comments removed and its string literals intact. */
    private static String code() {
        return stripComments(BssItemWiringTest.readSource(MODULE));
    }

    /** The body of {@code postInit()} — the hook the invariant is about. */
    private static String postInit() {
        return bodyOf(code(), POST_INIT);
    }

    /** The fields {@code postInit()} guards, in the order the guards appear. */
    private static List<String> guardedFields(String postInitBody) {
        return ORDERING_GUARD_ON.matcher(postInitBody).results()
                .map(result -> result.group(1))
                .toList();
    }

    /**
     * The fields of the composition root that {@code postInit()} mentions, in declaration order.
     *
     * <p>Derived from the class's own declarations rather than from {@code postInit()}'s guards,
     * because a guard that has been deleted stops being evidence of its own existence — the loop a
     * check like this would otherwise drive is built from exactly the thing whose absence it is meant
     * to detect.
     */
    private static List<String> fieldsPostInitTouches() {
        String postInit = postInit();
        return FIELD_DECLARATION.matcher(code()).results()
                .map(result -> result.group(1))
                .filter(field -> postInit.matches("(?s).*\\b" + field + "\\b.*"))
                .toList();
    }

    /**
     * Whether {@code text} still mentions {@code field} once every {@code requireNonNull} guard on
     * that field has been renamed out of the way.
     *
     * <p>This is the check behind {@link #everyMentionOfOneOfThisClasssFieldsInPostInitIsInsideItsOwnGuard()},
     * extracted so the same two lines can be run against a sample statement in
     * {@link #theseChecksCatchABrokenWiringAndIgnoreACorrectOne()}. The {@code field} it is given is
     * always either an {@code ORDERING_GUARD_ON} match or a literal in this file, so it never needs
     * regex quoting.
     */
    private static boolean mentionsAfterNeutralisingGuards(String text, String field) {
        return text.replaceAll("Objects\\.requireNonNull\\(\\s*" + field + "\\s*,",
                        "Objects.requireNonNull(GUARDED,")
                .matches("(?s).*\\b" + field + "\\b.*");
    }

    /**
     * A method body, by brace matching rather than by "everything from the signature to the end of
     * the file". The crude slice every other test in this repository uses happens to work for
     * {@code postInit()} because it is nearly the last method; it would quietly include the methods
     * declared between {@code registerBeans()} and it, and one of those ({@code getPlayerService()})
     * assigns a field of its own.
     */
    private static String bodyOf(String code, String signature) {
        int signatureAt = code.indexOf(signature);
        assertTrue(signatureAt >= 0, signature + " is gone from " + MODULE + ":\n" + code);
        int open = code.indexOf('{', signatureAt + signature.length());
        assertTrue(open >= 0, signature + " has no body:\n" + code);

        int depth = 0;
        for (int i = open; i < code.length(); i++) {
            char c = code.charAt(i);
            if (c == '{') {
                depth++;
            } else if (c == '}' && --depth == 0) {
                return code.substring(open + 1, i);
            }
        }
        throw new AssertionError(signature + " has an unterminated body in " + MODULE);
    }

    private static int count(Pattern pattern, String text) {
        int found = 0;
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            found++;
        }
        return found;
    }

    /**
     * Removes line comments and block comments and leaves everything else, string literals included
     * — the guard messages are literals and this class matches on them.
     *
     * <p>A character-state walk rather than a regex, because the three states overlap: a regex that
     * deleted a line comment to end of line would corrupt a URL in a literal, and one that deleted
     * a block comment naively would stop at the first star-slash inside a literal. Neither shape
     * exists in this file today; a walk is right anyway, because this helper decides what every
     * other assertion in the class is allowed to see.
     */
    private static String stripComments(String source) {
        StringBuilder out = new StringBuilder(source.length());
        boolean inLine = false;
        boolean inBlock = false;
        boolean inString = false;
        boolean escaped = false;

        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            char next = i + 1 < source.length() ? source.charAt(i + 1) : '\0';

            if (inLine) {
                if (c == '\n') {
                    inLine = false;
                    out.append(c);
                }
                continue;
            }
            if (inBlock) {
                if (c == '*' && next == '/') {
                    inBlock = false;
                    i++;
                }
                continue;
            }
            if (!inString) {
                if (c == '/' && next == '/') {
                    inLine = true;
                    i++;
                    continue;
                }
                if (c == '/' && next == '*') {
                    inBlock = true;
                    i++;
                    continue;
                }
                inString = c == '"';
            } else if (escaped) {
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                inString = false;
            }
            out.append(c);
        }
        return out.toString();
    }

}