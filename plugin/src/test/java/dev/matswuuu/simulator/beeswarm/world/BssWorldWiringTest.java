package dev.matswuuu.simulator.beeswarm.world;

import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest.stripCommentsAndStrings;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Wiring claims for the world family, asserted from source because nothing at runtime can.
 *
 * <h2>Why source</h2>
 *
 * <p>{@code registerEventListeners()} needs a live {@code Plugin} and a completed {@code preInit()},
 * and {@code WorldHiveSlots}'s production read needs a {@code dev.matswuuu.world.BaseWorld}, which
 * cannot be mocked here at all — verified rather than assumed: a Mockito mock of it fails with
 * {@code NoClassDefFoundError: ru/cristalix/core/build/BuildWorldState}. Both of the facts below are
 * invisible to a green suite for exactly that reason, so they are pinned here in the shape every
 * other wiring claim in this repository takes.
 *
 * <h2>What is genuinely at stake</h2>
 *
 * <ol>
 *   <li><b>{@code super.registerEventListeners()} runs first.</b> Dropping it unregisters the zone
 *       service, which holds {@code HiveManager} — so no player could ever start a conversion, with
 *       no error anywhere. That is this project's signature failure: a registration that is silent
 *       when missing. Same argument, same assertion, as
 *       {@code BssSpecialItemWiringTest.theSpecialItemHandlerIsRegisteredAfterThePlatformsOwn}.</li>
 *   <li><b>The world id is resolved, never a Bukkit world name.</b> {@code WorldChangeNotifier} is
 *       handed two lambdas that both go through {@code worldService}, and it cannot name a
 *       {@code World} at all. The three live bugs the world-identity ruling fixed
 *       ({@code FieldService.getFlowerBlock}, {@code SprinklerService.place}'s too-close guard, and
 *       {@code WorldFlowers}' {@code Bukkit.getWorld(id)}) were all a {@code getName()} compared
 *       against a {@code SimulatorWorld} id, with nothing throwing.</li>
 * </ol>
 */
class BssWorldWiringTest {

    /** {@code BeeSwarmSimulatorModule.registerEventListeners()}, comments and strings removed. */
    private static String registerEventListenersBody() {
        String source = BssItemWiringTest.readSource("BeeSwarmSimulatorModule.java");
        int start = source.indexOf("protected void registerEventListeners()");
        assertTrue(start >= 0,
                "registerEventListeners() is gone from BeeSwarmSimulatorModule:\n" + source);
        return stripCommentsAndStrings(source.substring(start));
    }

    @Test
    @DisplayName("the world notifier is registered AFTER the platform's own listener hook")
    void theNotifierIsRegisteredAfterThePlatformsOwn() {
        String body = registerEventListenersBody();
        int platform = body.indexOf("super.registerEventListeners()");
        int notifier = body.indexOf("new WorldChangeNotifier(");

        assertTrue(platform >= 0,
                "the override must call the platform's own registration, which is where "
                        + "ZoneIntersectionService - and therefore HiveManager - is registered:\n"
                        + body);
        assertTrue(notifier >= 0,
                "the world notifier is not registered at all:\n" + body);
        assertTrue(platform < notifier,
                "super.registerEventListeners() must come FIRST. Dropping or reordering it "
                        + "unregisters the zone service, so HiveManager is never polled, no player "
                        + "can ever start a conversion, and nothing anywhere reports an error");
    }

    @Test
    @DisplayName("the notifier is a bare new, not a fourth handed-out service")
    void theNotifierIsNotAServiceField() {
        String source = BssItemWiringTest.readSource("BeeSwarmSimulatorModule.java");
        // Imports are dropped along with the comments: the import of the notifier is not a field, and
        // counting it as one would make this assertion pass or fail for the wrong reason.
        String declarations = stripCommentsAndStrings(
                        source.substring(0, source.indexOf("protected void registerBeans()")))
                .lines()
                .filter(line -> !line.strip().startsWith("import "))
                .reduce("", (a, b) -> a + b + "\n");

        assertFalse(declarations.contains("WorldChangeNotifier"),
                "WorldChangeNotifier must not be a field of the composition root. Its only reader is "
                        + "PluginManager.registerEvents - a registry that keeps its own list - so a "
                        + "field would be a second reference to something already reachable, which is "
                        + "the rule the module's class comment states and BssItemWiringTest enforces "
                        + "for the three services it does hand out:\n" + declarations);
    }

    @Test
    @DisplayName("both world-id seams resolve through SimulatorWorldService, not a Bukkit world name")
    void bothWorldIdSeamsResolveThroughTheService() {
        String body = registerEventListenersBody();

        assertTrue(body.contains("worldService.getStartingWorld().getId()"),
                "the join seed must name the starting SimulatorWorld's id:\n" + body);
        assertTrue(body.contains("worldService.getWorld(world).map(SimulatorWorld::getId)"),
                "the change must translate the Bukkit world through the service and read the "
                        + "SimulatorWorld id:\n" + body);
        assertFalse(body.contains("getWorld().getName()"),
                "and no seam may read a Bukkit world name. FieldService.getFlowerBlock, "
                        + "SprinklerService.place's too-close guard and WorldFlowers' Bukkit.getWorld "
                        + "were three live bugs from exactly that comparison, and nothing threw:\n"
                        + body);
    }

    @Test
    @DisplayName("WorldHiveSlots reads the STARTING world, which is what settles the bare-V3 hazard")
    void hiveSlotsReadTheStartingWorld() {
        String source = stripCommentsAndStrings(BssItemWiringTest.readSource("WorldHiveSlots.java"));

        assertTrue(source.contains("worldService.getStartingWorld()"),
                "the slot list must come from the starting world - the monolith's world - so there is "
                        + "never a second world's coordinates in the index space a bare V3 comes "
                        + "from:\n" + source);
        assertFalse(source.contains("worldService.getWorlds()"),
                "and it must NOT loop every world. That was the shape recorded as an undetectable "
                        + "hazard: a V3 carries no world, so a slot from another world would be "
                        + "handed to a bee standing in this one with nothing to notice. The world "
                        + "config is what removed the reason for the loop:\n" + source);
    }

    @Test
    @DisplayName("the frozen change-world channel is sent by exactly the one class that owns it")
    void theChangeWorldChannelHasExactlyOneSender() {
        String notifier = BssItemWiringTest.readSource("WorldChangeNotifier.java");
        assertTrue(notifier.contains("BssChannel.CHANGE_WORLD"),
                "WorldChangeNotifier is the writer the whole world family exists to supply:\n"
                        + notifier);
        assertFalse(BssItemWiringTest.readSource("BeeSwarmSimulatorModule.java")
                        .contains("BssChannel.CHANGE_WORLD"),
                "and the composition root must not send it too - it registers the notifier and "
                        + "resolves the two id seams, and a second send site would be a second place "
                        + "for the channel's meaning to live");
    }

}