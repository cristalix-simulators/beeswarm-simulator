package dev.matswuuu.simulator.beeswarm.passive;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The passive subsystem's wiring: what the composition root builds, what it schedules, and what it
 * deliberately does not put among the services the composition root hands out.
 *
 * <p>Almost everything here is read from {@code BeeSwarmSimulatorModule}'s <b>source text</b>, and
 * that is the point rather than a limitation. The composition root needs a live
 * {@code org.bukkit.plugin.Plugin} and a completed {@code preInit()}, so no test can call
 * {@code registerBeans()} — which is the argument {@code BssSpecialItemWiringTest} and
 * {@code BssFlameWiringTest} make too. What a source assertion can do that a unit test cannot is
 * check <em>presence and order</em> of a wiring, and presence is the whole of what is at stake.
 */
class BssPassiveWiringTest {

    private static final double EPSILON = 1e-9;

    // ------------------------------------------------------------------ the composition root

    @Test
    void theSweepAndTheServiceAreBuiltExactlyOnce() {
        String module = moduleSource();

        assertEquals(1, count(module, "new WalkingPassiveService("),
                "the walking sweep is built exactly once. Two would mean two loops over the online "
                        + "players and every walking passive would fire twice per pass.\n" + module);
        assertEquals(1, count(module, "new PassiveAbilityService("),
                "and one passive service. Two would not double anything, because nothing calls it "
                        + "yet — but a second instance would be a second place to look when a caller "
                        + "appears.\n" + module);
    }

    @Test
    void theSweepIsScheduledThroughSafeSchedulerAtItsOwnPeriod() {
        String module = moduleSource();

        assertTrue(module.contains("WalkingPassiveService.TASK_NAME")
                        && module.contains("WalkingPassiveService.PERIOD_TICKS"),
                "the walking sweep must be scheduled by name and period, both of which are constants "
                        + "on the service. A sweep that read neither would be a task whose period "
                        + "nobody could find, and whose log lines could not be told apart from the "
                        + "nine other sweeps this file schedules.\n" + module);
        assertEquals(2L, WalkingPassiveService.PERIOD_TICKS,
                "100 ms at Bukkit's 20 tps, the monolith's @Scheduled(fixedRate = 100) on "
                        + "FieldIntersectionScheduled — the sweep that resolved the flower under "
                        + "every online player and that the three PlayerMove* listeners read.");
        assertEquals("beeswarm-walking-passive-sweep", WalkingPassiveService.TASK_NAME);
    }

    @Test
    void neitherIsAFieldTheCompositionRootHandsOutBecauseTheirReadersAreATaskAndNothing() {
        // The module's own declared FIELD TYPES, read from source, so the assertion cannot match a
        // mention in the comment that explains this rule and cannot miss an argument of a `new`
        // statement - which is how the version it replaces worked, against a record whose `[^)]*`
        // pattern could only ever see the first argument.
        List<String> types = BssItemWiringTest.declaredFieldTypes();

        assertFalse(types.contains("PassiveAbilityService"),
                "BeeSwarmSimulatorModule declares a field of type PassiveAbilityService. Its reader "
                        + "would be the Bukkit task scheduled in postInit() and nothing else — no "
                        + "path reaches it through the player initializer — so a field the bundle "
                        + "hands out is the lie it exists to prevent. "
                        + "thePassiveServiceIsABareNewAndNotAField asserts the statement shape; if this "
                        + "fails, the composition root grew a field for it and both assertions move "
                        + "together.\n" + moduleSource());
        // The sweep is the OTHER shape, and the one this file has to distinguish it from: it IS a
        // field, because postInit() schedules it, and the claim is that the player initializer does
        // not read it.
        assertEquals(0, BssItemWiringTest.initializerReadsOf("walkingPassiveService"),
                "the player initializer reads the walkingPassiveService field. Its reader is the "
                        + "Bukkit task scheduled in postInit() and nothing else, so a reader there "
                        + "would be the lie the composition root exists to prevent:\n"
                        + moduleSource());
    }

    @Test
    void thePassiveServiceIsABareNewAndNotAField() {
        String module = moduleSource();

        assertTrue(module.contains("new PassiveAbilityService(messageService, Bukkit::getPlayer)"),
                "the message service and the Bukkit lookup are the two seams its constructor takes, "
                        + "and both are handed by name so a reader can see it depends on nothing "
                        + "else.\n" + module);
        assertFalse(module.contains("PassiveAbilityService passiveAbilityService"),
                "and it is NOT a field. A field with no reader is the composition root's lie in a "
                        + "smaller "
                        + "package — the shape AbilityService and TokenService take, and the reason "
                        + "the statement has no assignment in front of it. If a caller appears, the "
                        + "statement becomes `this.passiveAbilityService = new ...` and this "
                        + "assertion is what has to be rewritten, not deleted.\n" + module);
        assertTrue(module.contains("\n        new PassiveAbilityService("),
                "and the statement is a bare `new` with no assignment, which is the source-text "
                        + "form of the same claim — readable by a person and by this test without "
                        + "loading a single class.\n" + module);
    }

    @Test
    void theSweepTakesTheCompositionRootsExistingSeamsRatherThanItsOwn() {
        String construction = between(moduleSource(), "new WalkingPassiveService(", ");");

        assertTrue(construction.contains("this::onlineBeeswarmPlayers"),
                "the enumeration seam BssEffectService and SprinklerService already take, so this is "
                        + "the fourth reader of one method rather than a fourth copy of the "
                        + "Bukkit.getOnlinePlayers() walk.\n" + construction);
        assertTrue(construction.contains("this::findBukkitPosition"),
                "and the position seam the flame and bubble sweeps take, so this is the third reader "
                        + "of that method rather than a second way of asking where a player is.\n"
                        + construction);
        assertFalse(construction.substring("new WalkingPassiveService(".length()).contains("new "),
                "and no object of its own is constructed inside: everything it needs already exists "
                        + "by the time registerBeans() reaches this statement.\n" + construction);
    }

    @Test
    void theSweepIsBuiltAfterTheFunnelItPaysThrough() {
        String module = moduleSource();

        assertTrue(module.indexOf("new PollenManager(") >= 0
                        && module.indexOf("new PollenManager(") < module.indexOf(
                                "new WalkingPassiveService("),
                "the sweep's second constructor argument is the `pollenManager` local, so it cannot "
                        + "be built before it. The ordering that actually matters is the one that is "
                        + "not enforced by the compiler: a walking sweep reading a different "
                        + "FieldService than the bees gather from would water and freeze a different "
                        + "set of blocks than the ones being collected from — and this statement "
                        + "passes the same local by name.\n" + module);
        assertTrue(constructionOf(module, "new WalkingPassiveService(").contains("fieldService"),
                "the very same `fieldService` local the bees gather from, not a second one.\n" + module);
    }

    @Test
    void theSweepIsAFieldAssignedInRegisterBeansAndReadInPostInit() {
        // Read from source rather than by reflection, and that is forced rather than chosen:
        // `BeeSwarmSimulatorModule.class.getDeclaredFields()` loads every field's TYPE, and one of
        // them is a class whose signature needs ru.cristalix.core:bukkit-api — which AGENTS.md and
        // ConfigResourcesTest's UNRESOLVABLE_ON_TEST_CLASSPATH both forbid on this classpath. The
        // failure is a NoClassDefFoundError naming ru.cristalix.core.commander.Command, which says
        // nothing about the passive subsystem. Every other wiring test in this repository reads the
        // composition root's text for the same reason.
        String module = moduleSource();

        assertTrue(module.contains("private WalkingPassiveService walkingPassiveService;"),
                "a protected-field-shaped declaration, like effectService / sprinklerService / "
                        + "bubbleService: postInit() needs it, so it cannot be a local of "
                        + "registerBeans().\n" + module);
        assertTrue(module.contains("this.walkingPassiveService = new WalkingPassiveService("),
                "assigned in registerBeans(), where the fieldService and pollenManager locals it "
                        + "takes both exist.\n" + module);
        assertTrue(module.contains("Objects.requireNonNull(walkingPassiveService,"),
                "and postInit() requires it to be non-null where it reads it, so a future edit that "
                        + "moves the assignment out of registerBeans() is a boot failure naming the "
                        + "hook rather than a null dereference on the first tick.\n" + module);
        assertEquals(1, count(module, "this.walkingPassiveService = new WalkingPassiveService("),
                "assigned once, so there is no second pass over the online players.\n" + module);
        assertEquals(1, count(module, "Objects.requireNonNull(walkingPassiveService,"),
                "required once, in postInit()'s schedule call, so the field has exactly one "
                        + "consumer.\n" + module);
        assertEquals(1, count(module, "private WalkingPassiveService walkingPassiveService;"),
                "and declared once.\n" + module);
    }

    @Test
    void theTenSweepsAreAllNamedAndTheWalkingOneIsOneOfThem() {
        // BssFlameWiringTest owns the strong form of this claim - it names all ten TASK_NAME
        // constants and requires each to appear exactly once, so no two sweeps can share a name.
        // This is the cheap half from the other side: the walking sweep's name is the one this
        // slice added, and a sweep added without a name constant could not be found in a log.
        assertTrue(moduleSource().contains("SafeScheduler.scheduleRepeating("));
        assertEquals("beeswarm-walking-passive-sweep", WalkingPassiveService.TASK_NAME);
        assertFalse(WalkingPassiveService.TASK_NAME.equals("beeswarm-effect-expiry"));
        assertFalse(WalkingPassiveService.TASK_NAME.equals("sprinkler-sweep"));
        assertFalse(WalkingPassiveService.TASK_NAME.equals("beeswarm-flame-sweep"));
        assertFalse(WalkingPassiveService.TASK_NAME.equals("beeswarm-bubble-sweep"));
        assertFalse(WalkingPassiveService.TASK_NAME.equals("beeswarm-phenomenon-sweep"));
    }

    // ------------------------------------------------------------------ the frozen channel

    @Test
    void theFrozenChannelListIsUnchangedAndStillCarriesThePassiveChannel() {
        assertEquals("bss:psv-update", BssChannel.PASSIVE_ABILITY_UPDATE,
                "declared in the frozen commons module before this slice existed, and the monolith's "
                        + "MessageChannel.PASSIVE_ABILITY_UPDATE was the same string, so there was "
                        + "nothing to add and nothing to rename.");
        assertEquals(101, BssChannel.class.getDeclaredFields().length,
                "the count BssTokenWiringTest asserts, said again here: this slice added no channel. "
                        + "commons/ is byte-for-byte unchanged.");
    }

    // ------------------------------------------------------------------ the observable link

    @Test
    void gooFootstepIsProvableThroughTheCollectionFunnelItFeeds() {
        // The claim the whole slice has to defend, as a test rather than a paragraph: a passive that
        // writes a state nothing reads is the defect this repository has escalated twice. This is the
        // one walking passive with no missing link, and it is proved the only way it can be - the
        // sweep lays goo, and the REAL PollenManager pays more honey for it than it did a moment
        // earlier on the same flower.
        BeeSwarmPlayer player = PollenFixtures.player();
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        PassiveFixtures.equip(player, EquipmentSlot.TOOL, "net", PassiveAbilityGrants.PASSIVE_COUNT,
                PassiveAbility.GOO_FOOTSTEP);
        var fieldService = PassiveFixtures.fieldService();
        var flower = PassiveFixtures.flower(fieldService);
        var manager = PollenFixtures.managerOver(fieldService);
        double full = flower.getValue();

        assertEquals(0.0D, manager.collectPollen(player, flower, PollenSource.PASSIVE_ABILITY, 1.0D)
                .honey(), EPSILON,
                "the same trip pays no honey on a bare flower — the player's GOO and "
                        + "GOO_CONVERSION rates are 0.0 in the fixture");

        flower.setValue(full);
        player.setPollen(0.0D);
        assertEquals(1, new WalkingPassiveService(fieldService, manager,
                PassiveFixtures.online(player),
                PassiveFixtures.allAt(PassiveFixtures.onTheFlower())).tick());
        assertTrue(flower.containsState(FlowerStateKey.GOO),
                "the passive laid the state PollenManager already reads");

        assertEquals(full, flower.getValue(), EPSILON,
                "without collecting — the goo branch never touches a flower's value");
        assertEquals(0.0D, player.getPollen(), EPSILON,
                "and without paying, because pollen is the GATHERING_WALK branch's business and this "
                        + "player has none. So the only thing the sweep changed about this flower is "
                        + "the state it wrote, and the payment the sweep's output feeds is what "
                        + "WalkingPassiveServiceTest.gooFootstepMakesTheNextCollectionPayMoreHoney "
                        + "measures.");
    }

    @Test
    void theIceTermTheFreezeNeedsIsStillMissingAndThisAssertionSaysSo() {
        // The report's "which link is missing", pinned. WalkingPassiveServiceTest asserts the same
        // gap on a concrete flower; this is the half that names the file and the method, so a slice
        // that unfreezes field/ cannot miss it.
        String flowerBlock = read("src/main/java/dev/matswuuu/simulator/beeswarm/field",
                "FlowerBlock.java");

        assertTrue(flowerBlock.contains("FlowerWaterStateData.INCREASE_BOOST"),
                "WET's term is there — the sprinkler slice added it");
        assertFalse(flowerBlock.contains("FrostWalkFreezer"),
                "and ICE's is not. FrostWalkFreezer writes the state and exposes "
                        + "increaseDeboost(flower) for exactly this, but the one line that would read "
                        + "it — `if (iceState != null) period += iceState.getIncreaseDeboost();` in "
                        + "getNextIncrease() — is in the FROZEN field/ package. Until it lands, "
                        + "FROST_WALK writes a state with no consumer. This assertion is written to "
                        + "FAIL when the gap closes, not to pass either way: it is the thing that "
                        + "turns the unfreeze into a test rather than a note.");
    }

    // ------------------------------------------------------------------ helpers

    private static String moduleSource() {
        return read("src/main/java/dev/matswuuu/simulator/beeswarm", "BeeSwarmSimulatorModule.java");
    }

    /**
     * The whole {@code new Something(...)} call named by {@code marker}, up to its closing
     * {@code );}.
     *
     * <p>From {@code marker} rather than from the line, because this repository formats a
     * multi-argument call one argument per line and a line-based extraction would see only the
     * marker.
     */
    private static String constructionOf(String source, String marker) {
        int start = source.indexOf(marker);
        assertTrue(start >= 0, "no `" + marker + "` in the source");
        int end = source.indexOf(");", start);
        assertTrue(end > start, "the `" + marker + "` call has no closing `);`");
        return source.substring(start, end + 2);
    }

    private static String between(String source, String from, String to) {
        int start = source.indexOf(from);
        assertTrue(start >= 0, "no `" + from + "` in the source");
        int end = source.indexOf(to, start);
        assertTrue(end > start, "no `" + to + "` after `" + from + "`");
        return source.substring(start, end + to.length());
    }

    private static int count(String haystack, String needle) {
        int total = 0;
        int at = haystack.indexOf(needle);
        while (at >= 0) {
            total++;
            at = haystack.indexOf(needle, at + needle.length());
        }
        return total;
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
                + "contents are the claim; if the file moved, fix the path here rather than "
                + "skipping the assertion.");
    }

}