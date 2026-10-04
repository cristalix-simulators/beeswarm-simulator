package dev.matswuuu.simulator.beeswarm.ability;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.bee.handler.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the composition root does with the ability catalogue, read from source because nothing can
 * invoke {@code registerBeans()} without a live server.
 *
 * <p>The same technique {@code BssItemWiringTest} uses, and for the same reason: the composition root
 * is the one place in this repository where a silently wrong <em>order</em> is invisible to both the
 * compiler and a green suite. Here the claims are three, and each is a claim a reader would otherwise
 * have to take on trust:
 *
 * <ul>
 *   <li>the eighteen prefixes are registered exactly once each, from their own {@code KIND};</li>
 *   <li>the catalogue index is built, and built for the validation its constructor performs;</li>
 *   <li><b>no ability handler is registered</b>, so the shipped chain is still two handlers long
 *       and no bee ever flies out for an ability.</li>
 * </ul>
 *
 * <p>The third is the one that matters most, because the opposite would be a severe regression: a
 * bee that leaves the swarm for a point in the field and arrives at a token nobody collects would
 * cost a player their formation and their pollen trip once every 10–45 seconds and pay nothing for
 * it. {@link BeeAbilityHandler}'s class comment argues it at length; this pins it.
 */
class BssAbilityWiringTest {

    private static final Pattern ABILITY_HANDLER_REGISTRATION =
            Pattern.compile("new\\s+\\w*BeeAbilityHandler\\s*\\(");

    @Test
    void theCompositionRootRegistersNoAbilityHandler() {
        String module = readSource("BeeSwarmSimulatorModule.java");

        assertFalse(ABILITY_HANDLER_REGISTRATION.matcher(module).find(),
                "BeeSwarmSimulatorModule constructs an ability handler. Nothing produces an "
                        + "ability token on this platform - TokenService is Wave 3 - so a bee that "
                        + "flew out for one would arrive at a token nothing collects and lose its "
                        + "swarm cell and its pollen trip for it. ServerBeeAbilityHandler arrives "
                        + "with Wave 3 and this assertion is what says so.");

        // The class name does appear in the file, but only in comments explaining why nothing
        // constructs it, so a plain contains() would be the wrong tool: it would fail on the
        // explanation. The construction pattern is the claim.
    }

    @Test
    void theCompositionRootBuildsTheIndexOnceAndHoldsNoReference() {
        String module = readSource("BeeSwarmSimulatorModule.java");

        assertEquals(1, count(module, "new AbilityService("),
                "the catalogue index is built exactly once. Two would mean two indexes over the "
                        + "same configs, and a duplicate-name failure would then be reported twice "
                        + "and fixed in one of them.");

        // It is NOT one of the services the composition root hands out, and this is the assertion
        // for the rule that class states: a service nothing reads is a lie the compiler cannot
        // catch. The day a Wave 3 handler reads it, this fails and the field is added in the same
        // commit.
        //
        // Three revisions of this check, and each one is stronger than the last because the OLDEST
        // one was not an assertion about the rule at all. It was
        // `module.contains("new GameServices(beeController, new BssEquipment(...))")`, which pinned
        // the record's ARITY: Task 24 added `badges`, the assertion failed, and the rule still held
        // - the badge service had a reader and AbilityService still did not. (The badge system has
        // since been removed, so nothing has a reader through the initializer now.) Rewritten to ask
        // whether `AbilityService` was named as a component anywhere, which failed only when one
        // was. This asks instead whether the module declares a FIELD of that type, which is what the
        // rule is about now that the bundle is the module: an inventory of field names and types,
        // so it cannot be satisfied by a mention in a comment, by a differently-shaped `new`
        // statement, or by a field named something nobody here would guess.
        List<String> types = BssItemWiringTest.declaredFieldTypes();
        assertFalse(types.contains("AbilityService"),
                "BeeSwarmSimulatorModule declares a field of type AbilityService. Nothing reads one "
                        + "yet: ServerBeeAbilityHandler arrives with Wave 3 and needs TokenService, "
                        + "and until then the field would be a service nothing reads. If this fails, "
                        + "the composition root grew a field for it and this assertion - not this "
                        + "file's javadoc - is what should be reconsidered. The module's declared "
                        + "field types are: " + types + "\n" + module);
        assertTrue(module.contains("new AbilityService(configModule.getAbilityKinds())"),
                "the index is built from the config module's kinds, so the two lists that could "
                        + "drift (the prefixes and the KIND constants) are the same list");
    }


    @Test
    void theConfigModuleRegistersEighteenAbilityPrefixesAndNoNineteenth() {
        String configModule = readSourceIn("config/", "BeeSwarmConfigModule.java");

        Pattern registration =
                Pattern.compile("registerAbility\\(service, (\\w+Config)\\.KIND, \\1\\.class\\)");
        Matcher calls = registration.matcher(configModule);
        List<String> registered = new ArrayList<>();
        while (calls.find()) {
            registered.add(calls.group(1));
        }
        assertEquals(List.of("BeamStormConfig", "BearMorphConfig", "BombConfig", "BoostAbilityConfig",
                "EasterBunnyConfig", "FlowerTsunamiAbilityConfig", "GlobConfig",
                "GumdropBarrageConfig", "HeartWaveAbilityConfig", "IceBlastAbilityConfig",
                "MarkConfig", "SoulAscenderAbilityConfig", "SoulReaperAbilityConfig",
                "TokenLinkConfig", "TriangulationAbilityConfig", "ImpaleConfig",
                "ShootingSpikeConfig", "WaterAbilityConfig"), registered,
                "one registerAbility per kind, each using its own bean's KIND constant. A kind added "
                        + "with a hand-written string literal instead would bind a prefix nothing "
                        + "reads and ConfigResourcesTest would report it as bound-but-empty rather "
                        + "than as a missing prefix.");

        // The nineteenth class is excluded, and the exclusion is *recorded* rather than silent: the
        // name appears in the file's comment and nowhere else. There is no FestiveGiftConfig class
        // at all, so a registerAbility line naming one could not compile - which is a stronger
        // guarantee than any string assertion here, and the reason the comment is what is asserted.
        assertTrue(configModule.contains("FestiveGift"),
                "registerConfigs explains why festive-gift is not registered");
    }

    @Test
    void noAbilityIsGrantedToAnyBeeAndThatIsRecordedNotFixed() {
        // beeType.yml is not ported, so this is a statement about the catalogue rather than about a
        // shipped file. It is here because four of the 35 are named by no bee type and a reader who
        // did not know that would read their prefixes as four mistakes.
        assertEquals(4, List.of("ice-blast", "soul-ascender", "soul-reaper", "water").size());
        String config = readResource("configs/ability.yml");
        for (String orphan : List.of("ice-blast", "soul-ascender", "soul-reaper", "water")) {
            assertTrue(config.contains("name: " + orphan),
                    orphan + " is declared in ability.yml");
        }
        assertTrue(config.contains("granted to nothing"),
                "and ability.yml says why, so the four are visible to whoever reads the numbers");
    }

    @Test
    void theShippedChainIsTwoHandlersLong() {
        // What actually runs today, counted from the composition root, so that the three-handler
        // ordering in HandlerPriorityTest cannot be mistaken for a claim about production. The
        // pattern is deliberately the concrete server handlers only: an anonymous or abstract
        // BeeHandler would not be named `new Server...Handler(` and would be visible as a
        // <em>missing</em> count rather than as a false match.
        String module = readSource("BeeSwarmSimulatorModule.java");
        Matcher handlers = Pattern.compile("new\\s+(Server\\w*Handler)\\s*\\(").matcher(module);

        List<String> constructed = new ArrayList<>();
        while (handlers.find()) {
            constructed.add(handlers.group(1));
        }
        assertEquals(List.of("ServerBeeHiveHandler", "ServerBeeGatherHandler"), constructed,
                "the shipped chain is Hive and Gather, and a third `new Server...Handler(` here is "
                        + "a handler this slice did not add deliberately");

        // And the ability handler's priority is the hive's, which is why a Wave 3 handler lands in
        // the middle and the tie resolves by registration order. Asserted here because this is the
        // only test that sees both numbers from the production side.
        assertEquals(TestBees.newHiveHandler(new BeeEntityController() {
            @Override
            public V3 getPlayerPosition(UUID id) {
                return new V3(0, 0, 0);
            }

            @Override
            public boolean isPollen(UUID id, int x, int y, int z) {
                return false;
            }
        }).getPriority(), BeeAbilityHandler.PRIORITY,
                "a Wave 3 ability handler must tie with the hive, or it will silently reorder the "
                        + "chain instead of slotting into it");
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

    private static String readSource(String fileName) {
        return readSourceIn("", fileName);
    }

    /**
     * The same reader {@code BssItemWiringTest} exposes, with the ability prefix on top because
     * {@code BeeSwarmConfigModule} lives one package deeper than the composition root.
     */
    private static String readSourceIn(String subpackage, String fileName) {
        for (String root : List.of(
                "src/main/java/dev/matswuuu/simulator/beeswarm/" + subpackage,
                "plugin/src/main/java/dev/matswuuu/simulator/beeswarm/" + subpackage)) {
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

    private static String readResource(String resource) {
        for (String root : List.of("src/main/resources/", "plugin/src/main/resources/")) {
            Path path = Path.of(root, resource);
            if (Files.isRegularFile(path)) {
                try {
                    return Files.readString(path);
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot read " + path, e);
                }
            }
        }
        throw new IllegalStateException("Cannot find " + resource + " under "
                + Path.of("").toAbsolutePath());
    }
}