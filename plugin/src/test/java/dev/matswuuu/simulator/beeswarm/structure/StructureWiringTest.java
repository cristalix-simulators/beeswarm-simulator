package dev.matswuuu.simulator.beeswarm.structure;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The composition root's structure wiring, asserted from source because nothing can call
 * {@code registerBeans()} or {@code postInit()} without a live server — the same reason
 * {@code BssEffectWiringTest} and {@code BssItemWiringTest} do it.
 *
 * <h2>Three things have to be true and none of them is visible from a unit test</h2>
 *
 * <ol>
 *   <li><b>The service is built in {@code registerBeans()} and placed in {@code postInit()}.</b>
 *       {@code AbstractModule.init()} runs {@code preInit() → registerBeans() → postInit()}, so a
 *       placer called from {@code registerBeans()} would be running before the world hooks and before
 *       the bee tick exist.</li>
 *   <li><b>Exactly four rules are registered.</b> Six kinds ship; a fifth would mean a subsystem
 *       that does not exist has been invented. Task 37 asserted one (the booster); Task 53 asserted
 *       two (the booster and the dispenser) and added the reward-service wiring those two share;
 *       the sprout slice asserted three; this one asserts four.</li>
 *   <li><b>The structure service is a field of the composition root and nothing outside it reads
 *       it.</b> The NPC's right-click callback is the reader, {@link StructureService} holds the
 *       rule in its own map, and a field the player initializer reaches would be the lie that
 *       class's own javadoc exists to prevent.</li>
 * </ol>
 */
class StructureWiringTest {

    @Test
    void theCompositionRootBuildsTheServiceInRegisterBeansAndPlacesItInPostInit() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");

        int build = module.indexOf("this.structureService = new StructureService(");
        assertTrue(build >= 0, "registerBeans() must build it, or postInit() finds null");
        assertTrue(module.contains("System::currentTimeMillis,"),
                "production's clock is the system one; the injected LongSupplier is the test seam and "
                        + "nothing else may pass it");
        assertTrue(module.contains("configModule.getStructureConfig().get().getStructuresById()"),
                "and the registry is built from the shipped config, or the server would place no NPCs");

        int place = module.indexOf("structureNpcPlacer,");
        assertTrue(place > 0, "postInit() must call placeAll() through the built placer");
        assertTrue(module.contains(".placeAll();"),
                "the placer's whole job is placeAll() and nothing else calls it");
    }

    @Test
    void exactlyFourStructureKindsAreRegisteredAndOnlyBlenderAndTheConverterAreNot() {
        // Was `exactlyOneStructureKindIsRegisteredAndItIsTheBooster`, which asserted 1 and read
        // "six kinds ship and one has a rule". Task 53 registered the second rule and the count moved
        // to 2; the sprout slice registered the third; this one registers the fourth. The assertion has
        // got stronger each time: it now names every registered kind AND names the two that are left,
        // which is the form that survives another slice adding one. The count is the cheap half and it
        // exists so that a FIFTH rule has to be a deliberate edit to this test rather than an accident.
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");

        assertEquals(4, count(module, "this.structureService.register(StructureType."),
                "six kinds ship and four have rules; a fifth would mean inventing a subsystem "
                        + "that does not exist");
        assertTrue(module.contains("this.structureService.register(StructureType.BOOSTER,"),
                "the booster is ported and registered");
        assertTrue(module.contains("this.structureService.register(StructureType.DISPENSER,"),
                "the dispenser is ported: its reward system is the platform's own "
                        + "RewardService, which SimulatorModule builds in preInit()");
        assertTrue(module.contains("this.structureService.register(StructureType.SPROUT_SUMMONER,"),
                "the sprout summoner is ported. Task 37 refused it by name - 'there is no "
                        + "SproutService on this platform at all' - and both of that refusal's causes "
                        + "are gone: field/ was unfrozen and the reward system landed. A rule that "
                        + "draws a kind and calls getRandomField(ANY, bees) needs neither");
        assertTrue(module.contains("this.structureService.register(StructureType.ANT_ACCESSOR,"),
                "and the ant accessor is ported, which is this slice's other half. Task 37 refused it "
                        + "with 'challenge/ant/ does not exist here'; the challenge landed two waves "
                        + "ago and the ant-pass item it spends landed with this registration, so the "
                        + "rule is four statements and it starts a real challenge");
        for (StructureType absent : List.of(StructureType.BLENDER, StructureType.INSTANT_CONVERTER)) {
            assertFalse(module.contains("this.structureService.register(" + absent.name() + ","),
                    absent + " must stay unregistered: " + StructureService.missingRule(absent));
        }
    }

    /**
     * The ant accessor's rule is the ONE production caller {@code startChallenge} has ever had, so the
     * wiring between the two is the whole claim of this slice's second half.
     *
     * <p>Three things have to hold together and none of them is visible from a unit test that cannot
     * call {@code registerBeans()}: the rule holds the challenge <b>service</b> rather than a lambda
     * (a lambda would satisfy every other assertion while hiding a service that is not the field), it
     * is registered <b>after</b> {@code this.antChallengeService} is assigned (a rule built over a
     * field that has not been assigned starts challenges against null), and it takes the concrete
     * player service, because {@code takeItem}'s parameter is that service's own type parameter.
     */
    @Test
    void theAntAccessorRuleTakesTheChallengeServiceThePlayerServiceAndTheChatSeam() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");

        int register = module.indexOf("this.structureService.register(StructureType.ANT_ACCESSOR,");
        assertTrue(register >= 0, "registerBeans() must register the ant accessor's rule");
        String tail = module.substring(register, Math.min(module.length(), register + 400));

        assertTrue(tail.contains("new AntAccessorStructureService("),
                "and it is the rule class, whose javadoc holds the monolith's four statements");
        assertTrue(tail.contains("this.antChallengeService"),
                "over the SERVICE and not a lambda: `AntChallengeService.startChallenge` had three "
                        + "readers and no way in, and a lambda would hide that this is the field "
                        + "postInit() also schedules the sweep from");
        assertTrue(tail.contains("beeswarmPlayerService"),
                "and the concrete BeeSwarmPlayerService, not the base class's wildcard "
                        + "SimulatorPlayerService<?> - takeItem's parameter is the service's own type "
                        + "parameter, so the wildcard form would not compile at the call site");
        assertTrue(tail.contains("this::notifySproutPlayer"),
                "and the existing chat-line seam rather than a second copy of it: it is already "
                        + "Player#sendMessage(String) with the logged-out race handled");

        // ORDER, because a rule built over an unassigned field is the failure nothing else catches.
        int service = module.indexOf("this.antChallengeService = new AntChallengeService(");
        assertTrue(service >= 0, "the composition root must still construct the challenge service");
        assertTrue(service < register,
                "the rule registration must come AFTER the assignment, or the rule holds null and "
                        + "the first press of an ant-accessor NPC throws a NullPointerException out "
                        + "of a Bukkit right-click callback");
        // Comments stripped, and that is the point rather than tidiness: the rule's own class javadoc
        // quotes the monolith's `antChallengeService.startChallenge(user)` inside a <pre>{@code}</pre>
        // block, so a count over the raw file is two and asserts nothing. Every other count in this
        // class reads stripped source for the same reason.
        String rule = stripComments(sourceOf("structure/antaccessor", "AntAccessorStructureService.java"));
        assertEquals(1, count(rule, "startChallenge("),
                "and the RULE's CODE calls startChallenge exactly once. Zero would mean the challenge "
                        + "is a service with no reader again; two would start and overwrite a "
                        + "challenge for a single press");
        assertEquals(0, count(stripComments(module), "startChallenge("),
                "and the composition root calls it ZERO times directly, which is the same position "
                        + "the challenge was in before this slice and is now correct rather than a "
                        + "refusal: the door is the rule, and a second direct caller would be a "
                        + "second place a challenge could start");
    }

    /**
     * The sprout rule's two collaborators, asserted the way the dispenser's are.
     *
     * <p>Same shape and same reason: the wiring is the whole content of the rule, and nothing
     * visible from a unit test can see it because a test cannot call {@code registerBeans()}. Two
     * facts have to hold together — the rule needs the {@link dev.matswuuu.simulator.beeswarm.field.FieldService}
     * to pick a field at all, and it needs the {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService}
     * whose absence Task 37 named.
     */
    @Test
    void theSproutSummonerRuleIsWiredToTheFieldServiceAndToTheSproutService() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");

        int register = module.indexOf("this.structureService.register(StructureType.SPROUT_SUMMONER,");
        assertTrue(register >= 0, "registerBeans() must register the sprout rule");
        String tail = module.substring(register, Math.min(module.length(), register + 300));

        assertTrue(tail.contains("new SproutSummonerStructureService("),
                "and it is the rule class, whose javadoc holds the monolith's five weights");
        assertTrue(tail.contains("fieldService"),
                "getRandomField(ANY, bees) is the rule's second step and there is one FieldService "
                        + "local, so the rule asks the very catalogue the bees gather from");
        assertTrue(tail.contains("this.sproutService"),
                "and the sprout service, which is a FIELD rather than a local for the reason "
                        + "sprinklerService is one: postInit() schedules its sweep");
    }

    @Test
    void theDispenserRuleIsWiredToThePlatformsOwnRewardServiceAndToTheGameObjectCatalogue() {
        // The wiring is the whole content of this slice, and none of it is visible from a unit test
        // that cannot call registerBeans(). Two facts have to hold together:
        //
        //   1. `rewardService` is the PLATFORM's, read off the protected SimulatorModule field. If
        //      this line built a RewardService instead, the dispenser would be paying through a
        //      service with no handlers registered - reward() would then throw
        //      IllegalStateException("No RewardHandler was found for %s and %s") on the first press,
        //      inside a Bukkit right-click callback.
        //   2. `gameObjectService` is handed over for VALIDATION, not for the payout: the platform's
        //      GameObjectRewardHandler creates and adds. Losing it would let create() throw on an
        //      unknown name instead of the rule refusing.
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");

        int register = module.indexOf("this.structureService.register(StructureType.DISPENSER,");
        assertTrue(register >= 0, "registerBeans() must register the dispenser rule");
        String tail = module.substring(register, Math.min(module.length(), register + 400));

        assertTrue(tail.contains("rewardService"),
                "the rule takes the platform's protected rewardService field by bare name - this "
                        + "module is a SimulatorModule subclass, so the field is readable here");
        assertTrue(tail.contains("gameObjectService"),
                "and the GameObjectService, which it uses to validate every items: name before "
                        + "handing the row over");
        assertFalse(stripComments(module).contains("new RewardService("),
                "this repository must not construct a reward service: the platform's already exists "
                        + "with two handlers on it, and a second one with none would throw on the "
                        + "first press");
        assertFalse(stripComments(module).contains("registerHandler("),
                "and it must not register a reward handler either - GameObjectRewardHandler is the "
                        + "platform's, it is already registered in preInit(), and a second handler "
                        + "with the same type parameters would win nondeterministically out of a "
                        + "HashSet");
    }

    @Test
    void theBoosterRuleGetsTheFieldServiceAndTheFieldEffectServiceItNeeds() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");

        int register = module.indexOf("this.structureService.register(StructureType.BOOSTER,");
        assertTrue(register >= 0);
        String tail = module.substring(register, Math.min(module.length(), register + 600));
        assertTrue(tail.contains("fieldService"),
                "getRandomField is the booster's first step and there is one FieldService local");
        assertTrue(tail.contains("new dev.matswuuu.simulator.beeswarm.effect.BssFieldEffectService("),
                "the booster is BssFieldEffectService's first production caller; wiring it with "
                        + "anything else means the effect is never started");
    }

    @Test
    void theResolutionDoesNotUseThePlatformsThrowingRequireLocation() {
        // Comments stripped, and that is the whole point of doing it here: the prose on both sides of
        // this decision NAMES requireLocation several times, so a raw-source check would be asserting
        // that the module still explains itself. This asks whether it CALLS it.
        String module = stripComments(sourceOf("", "BeeSwarmSimulatorModule.java"));

        assertFalse(module.contains("requireLocation("),
                "SimulatorWorldService.requireLocation(String) throws IllegalStateException when no "
                        + "world declares a point, and this line runs inside registerBeans() - before "
                        + "postInit() has started the bee tick - so a map missing one of ten NPC "
                        + "points would take the plugin down over a map annotation");
        assertTrue(module.contains("StructurePlacements.resolve("),
                "the walk that warns once and leaves that NPC unplaced is StructurePlacements'");
        assertTrue(module.contains("StructurePlacements.sorted(worldService.getWorlds())"),
                "and it must be sorted by world id, so the answer does not depend on the platform's "
                        + "iteration order");
    }

    @Test
    void thePlacerIsGivenTheCompositionRootsTwoLookups() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");

        assertTrue(module.contains("new StructureNpcPlacer("));
        String tail = module.substring(module.indexOf("new StructureNpcPlacer("),
                Math.min(module.length(),
                        module.indexOf("new StructureNpcPlacer(") + 400));
        assertTrue(tail.contains("this::findPlayer"),
                "a right-click names a Bukkit UUID and only the composition root knows how that "
                        + "becomes a BeeSwarmPlayer");
        assertTrue(tail.contains("findWorld"),
                "and the placer needs a world id turned into a Bukkit World for the same reason. "
                        + "The needle is the NAME rather than an inline `worldId ->` lambda on "
                        + "purpose: that resolution was hoisted into a `findWorld` local because "
                        + "two consumers need it - the placer here and the bubble sweep's "
                        + "WorldFlowers lambda - and a world identity resolved two ways is the "
                        + "hazard this repository spent four slices narrowing around. One named "
                        + "resolution, handed to both, is the stronger claim, and this assertion "
                        + "is what would notice it being inlined a second time.");
    }

    /**
     * Both structure services are fields of the composition root and neither is read from outside it.
     *
     * <p>Stated in two halves, because the negative is the half that matters and it moved. The old
     * assertion was "the record does not hold a {@code StructureService} component", which was true
     * of a carrier that has been deleted. It is now "the module holds them, and the player
     * initializer reads neither" - the same rule in the only terms the new carrier can be held to.
     *
     * <p>The module's own fields are not the claim. {@code postInit()} places the NPCs through
     * {@code structureNpcPlacer}, and {@code StructureNpcPlacer} is constructed over
     * {@code structureService} - both inside the composition root, which is what makes each a field
     * rather than a statement with no assignment. A reader by the player initializer would be the
     * lie.
     */
    @Test
    void neitherStructureServiceIsReadFromOutsideTheCompositionRoot() {
        String module = sourceOf("", "BeeSwarmSimulatorModule.java");
        assertTrue(module.contains("private StructureService structureService;"),
                "the NPC placer is constructed over it in registerBeans(), so it is a field of the "
                        + "composition root:\n" + module);
        assertTrue(module.contains("private StructureNpcPlacer structureNpcPlacer;"),
                "and the placer is a field because postInit() calls placeAll() on it:\n" + module);

        assertEquals(0, dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                        .initializerReadsOf("structureService"),
                "the player initializer reads the structureService field. Its only other reader is "
                        + "StructureNpcPlacer's NPC callback, reached from inside Wada - inside the "
                        + "composition root. The bundle exists for the initializer and it needs no "
                        + "structure service");
        assertEquals(0, dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                        .initializerReadsOf("structureNpcPlacer"),
                "and the placer's only reader is postInit()'s placeAll() call, also inside the "
                        + "composition root");
    }

    @Test
    void noStructureCodeRegistersAStatProviderOrSchedulesATask() {
        // Two project-wide rules this slice could have broken silently.
        assertEquals(0, countPackage("structure", "registerStatProvider"),
                "the StatProvider is registered ONCE, in BeeSwarmPlayer's constructor, and "
                        + "SimulatorPlayer has no unregisterStatProvider - a second registration "
                        + "would accumulate for the life of the player");
        assertEquals(0, countPackage("structure", "SafeScheduler"),
                "the placer is a one-shot boot step, not a sweep: there is nothing for the guard to "
                        + "protect and nothing to reschedule");
    }

    @Test
    void theConfigModuleRegistersThePrefixExactlyOnce() {
        String configModule = sourceOf("config", "BeeSwarmConfigModule.java");

        assertEquals(1, count(configModule, "service.registerConfig(StructureConfig.class,"),
                "a duplicate registration would bind the prefix twice and the second would overwrite "
                        + "the first");
        assertTrue(configModule.contains("\"simulator.beeswarm.structure\""),
                "and the prefix is the one configs/structure.yml declares");
    }

    // ------------------------------------------------------------------ source reading

    /**
     * Block and line comments removed, so an assertion about what the module <em>calls</em> cannot be
     * satisfied by prose that mentions it.
     *
     * <p>Deliberately not a Java parser: it drops {@code /* ... *}{@code /} spans and everything
     * after a {@code //} on each line, which is enough to make the checks here about code, and a
     * {@code String} literal containing either sequence would only over-strip - never turn a real
     * call into a comment.
     */
    private static String stripComments(String source) {
        StringBuilder out = new StringBuilder(source.length());
        boolean inBlock = false;
        for (int i = 0; i < source.length(); i++) {
            if (inBlock) {
                if (source.startsWith("*/", i)) {
                    inBlock = false;
                    i++;
                }
                continue;
            }
            if (source.startsWith("/*", i)) {
                inBlock = true;
                i++;
                continue;
            }
            if (source.startsWith("//", i)) {
                while (i < source.length() && source.charAt(i) != '\n') {
                    i++;
                }
                out.append('\n');
                continue;
            }
            out.append(source.charAt(i));
        }
        return out.toString();
    }

    private static int countPackage(String subpackage, String needle) {
        Path root = packageRoot().resolve(subpackage);
        if (!Files.isDirectory(root)) {
            root = packageRoot();
        }
        int uses = 0;
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                uses += count(Files.readString(file), needle);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot sweep " + root + " for '" + needle
                    + "'. This test would silently find none and pass.", e);
        }
        return uses;
    }

    private static int count(String text, String needle) {
        int uses = 0;
        int at = text.indexOf(needle);
        while (at >= 0) {
            uses++;
            at = text.indexOf(needle, at + needle.length());
        }
        return uses;
    }

    private static String sourceOf(String subpackage, String fileName) {
        Path base = packageRoot().resolve(subpackage);
        if (!Files.isDirectory(base)) {
            base = packageRoot();
        }
        try (var files = Files.walk(base)) {
            Path found = files.filter(path -> path.getFileName().toString().equals(fileName))
                    .findFirst().orElse(null);
            if (found != null) {
                return Files.readString(found);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot search " + base + " for " + fileName, e);
        }
        throw new IllegalStateException("Cannot find " + fileName + " under "
                + Path.of("").toAbsolutePath()
                + " - this test reads the composition root from source because nothing can invoke "
                + "registerBeans() or postInit() without a live server. If the module moved, fix the "
                + "path here rather than skipping the assertion.");
    }

    private static Path packageRoot() {
        Path root = Path.of("plugin/src/main/java/dev/matswuuu/simulator/beeswarm");
        if (!Files.isDirectory(root)) {
            root = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm");
        }
        assertTrue(Files.isDirectory(root), "cannot find the game's own source root from "
                + Path.of("").toAbsolutePath());
        return root;
    }
}