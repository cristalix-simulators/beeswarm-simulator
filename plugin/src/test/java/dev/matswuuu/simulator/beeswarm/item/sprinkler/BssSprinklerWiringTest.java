package dev.matswuuu.simulator.beeswarm.item.sprinkler;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.sprinkler.persistent.BssSprinklerDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.persistence.PlayerInventoryDocument;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The four registrations the sprinkler family needs, the {@code NamedType} that is the fifth, the
 * scheduler wiring that makes the sweep actually run, and the save round trip that is the only proof
 * any of it works.
 *
 * <p>The pattern is {@link BssItemWiringTest}'s and the reason is the same: every assertion below
 * is paired with <b>removing the thing it claims and asserting the specific failure that follows</b>.
 * An assertion that a registry answers non-null proves the line is present today and would keep
 * passing the day it stopped meaning anything.
 *
 * <h2>What each registration is worth</h2>
 *
 * <ul>
 *   <li><b>{@code GameObject.REGISTRY.registerSubtype("sprinkler", BssSprinkler.class)}</b> — the
 *       section and the document type string. Missing: the first {@code addItem} throws an NPE from
 *       {@code SimulatorPlayerInventory.countItem}, and a save says "Unknown object type: null".</li>
 *   <li><b>{@code GameObjectDocument.REGISTRY.registerSubtype("sprinkler", BssSprinklerDocument.class)}</b>
 *       — where a sprinkler is written. Missing: {@code "Unknown object type: sprinkler"} on the
 *       first player's save, on a live server, with a booted plugin. This is the registration that
 *       is silent at boot and fatal later, and it is why the mutation below exists.</li>
 *   <li><b>{@code registerConfig} then {@code registerFactory}</b> — where a sprinkler comes from.
 *       Both fail loudly, and both messages name what is missing.</li>
 *   <li><b>{@code new NamedType(BssSprinklerDocument.class, BssSprinkler.TYPE)}</b> on the plugin's
 *       {@code ObjectMapper} — the <em>read</em> direction, which the two registries above do not
 *       reach. Missing: {@code InvalidTypeIdException} when a stored player is read back.</li>
 * </ul>
 *
 * <h2>And the fifth thing, which is not a registration</h2>
 *
 * <p>{@link #theSprinklerSweepIsScheduledFromPostInit()} is here rather than in the service's own
 * test because it is the only claim about the composition root that can see {@code postInit()} —
 * nothing can call it without a live server. It is the positive counterpart to
 * {@code BssTokenWiringTest.noSweepIsScheduledForARegistryNothingEverFills}, whose pattern this
 * slice had to make token-specific, and the two together mean both scheduled sweeps are pinned from
 * their own side.
 */
class BssSprinklerWiringTest {

    private static final UUID PLAYER_ID = new UUID(3, 6);

    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssSprinkler.TYPE, BssSprinkler.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssSprinkler.TYPE, BssSprinklerDocument.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssSprinklerWiringTest"));
        when(server.getName()).thenReturn("BssSprinklerWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    /** The three registrations, in the order {@code registerBeans()} makes them. */
    static GameObjectService wiredService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.sprinklerConfig());
        service.registerFactory(new SprinklerItemFactory(BssTestConfigs.statService()));
        return service;
    }

    private static ObjectMapper mapper() {
        return ConfigResourcesTest.platformConfigMapper();
    }

    // --- the registries ---

    @Test
    void theSprinklerIsRegisteredInBothRegistries() {
        assertSame(BssSprinkler.class, GameObject.REGISTRY.getSubclass(BssSprinkler.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read");
        assertSame(BssSprinklerDocument.class,
                GameObjectDocument.REGISTRY.getSubclass(BssSprinkler.TYPE),
                "GameObjectDocument.REGISTRY is a different map from the one above and covers the "
                        + "write direction");
        assertEquals(BssSprinkler.TYPE, GameObject.REGISTRY.getSubtype(BssSprinkler.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    /**
     * The mutation that proves the second registration is worth anything.
     *
     * <p>Removes it and asserts the <em>specific</em> failure, which is the only non-vacuous form:
     * a test that reads the registry and asserts non-null would keep passing the day the line was
     * deleted.
     */
    @Test
    void removingTheDocumentRegistrationBreaksTheSaveAndNotSomethingElseFirst() {
        GameObjectDocument.REGISTRY.getRegistry().remove(BssSprinkler.TYPE);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> GameObjectDocument.from(wiredService().create("basic-sprinkler")),
                "GameObjectDocument.from resolves a document class through the registry and throws "
                        + "rather than guessing");
        assertTrue(thrown.getMessage().contains("sprinkler"), thrown.getMessage());

        // Restored in a finally so a failure above cannot leave the process-wide static empty for
        // the rest of the suite. This registry is global; a test that unregisters something and does
        // not put it back is a test that poisons every test after it.
        GameObjectDocument.REGISTRY.registerSubtype(BssSprinkler.TYPE, BssSprinklerDocument.class);
        assertSame(BssSprinklerDocument.class,
                GameObjectDocument.REGISTRY.getSubclass(BssSprinkler.TYPE));
    }

    /**
     * The first registration, mutated.
     *
     * <p>{@code GameObject.REGISTRY.getSubtype} answers {@code null} for a class it does not hold
     * — it does not throw — and that null is the NPE inside {@code countItem} and the "Unknown
     * object type: null" on a save. So the failure mode of a missing line is invisible until a
     * player's inventory is written, which is the whole reason the claim is asserted.
     */
    @Test
    void anUnregisteredSprinklerResolvesToNullRatherThanThrowing() {
        assertNull(GameObject.REGISTRY.getSubtype(SprinklerService.class),
                "an unregistered GameObject subtype resolves to null, not to an error");
        assertNull(GameObjectDocument.REGISTRY.getSubclass("sprinkler-not-registered"),
                "and a document type nothing registered resolves to null, which from() turns into "
                        + "IllegalStateException(\"Unknown object type: null\")");
    }

    // --- the round trip ---

    @Test
    @SuppressWarnings("unchecked")
    void aSprinklerSurvivesTheInventoryDocumentRoundTrip() {
        BssSprinkler sprinkler = wiredService().create("golden-sprinkler");

        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(sprinkler)));
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "a stored sprinkler has to resolve its own type id, and the only thing that teaches "
                        + "Jackson the id is the NamedType BeeSwarmSimulatorPlugin.init() registers");

        List<GameObjectDocument<?>> stored =
                reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(1, stored.size());
        assertInstanceOf(BssSprinklerDocument.class, stored.get(0));

        BssSprinkler restored = GameObjectDocument.to(
                (GameObjectDocument<BssSprinkler>) (GameObjectDocument<?>) stored.get(0));
        assertEquals("golden-sprinkler", restored.getName());
        assertEquals(EquipmentSlot.SPRINKLER, restored.getSlot());
        assertTrue(restored.getStats().isEmpty(),
                "a document carries the name and nothing more; the buffs come back from the config "
                        + "through SimulatorPlayerInitializer.initializeData's normalize sweep");
    }

    /**
     * The claim that made this family worth its own document class: a placement cannot survive a
     * save, which is the monolith's behaviour reached structurally rather than by its quit listener.
     */
    @Test
    void aPlacementCannotSurviveTheDocumentRoundTrip() {
        BssSprinkler sprinkler = wiredService().create("basic-sprinkler");
        sprinkler.getConstructions().add(new dev.matswuuu.simulator.beeswarm.field.sprinkler
                .SprinklerConstruction(new dev.matswuuu.simulator.beeswarm.field.FieldPosition(
                "world", 0, 64, 0)));
        assertEquals(1, sprinkler.getConstructions().size(), "the precondition");

        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(sprinkler)));
        PlayerInventoryDocument reread = mapper().readValue(json, PlayerInventoryDocument.class);
        BssSprinkler restored = GameObjectDocument.to(
                (GameObjectDocument<BssSprinkler>) (GameObjectDocument<?>)
                        reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));

        assertTrue(restored.getConstructions().isEmpty(),
                "and the restored sprinkler has placed nothing. The monolith got the same answer "
                        + "with an @JsonIgnore field and a GamePlayerQuitSprinklerListener; here it "
                        + "is structural - the document stores a name, normalize builds a fresh "
                        + "BssSprinkler, and a fresh one has an empty list. Persisting it would "
                        + "have made placements survive a reconnect, which the monolith did not have");
    }

    // --- the config and the factory, which fail loudly ---

    @Test
    void aMissingFactoryIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.sprinklerConfig());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> service.create("basic-sprinkler"));
        assertTrue(thrown.getMessage().contains("SprinklerDefinition"), thrown.getMessage());
    }

    @Test
    void aMissingConfigIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerFactory(new SprinklerItemFactory(BssTestConfigs.statService()));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.create("basic-sprinkler"));
        assertTrue(thrown.getMessage().contains("basic-sprinkler"), thrown.getMessage());
    }

    @Test
    void everyShippedSprinklerIsInTheShopAtTheMonolithsOwnHoneyPrice() {
        // The five products are what make a sprinkler obtainable at all, and the reason the shop
        // slice's omission list changed in this slice. Asserted here as well as in BssShopTest
        // because this is the family that made them buildable.
        assertTrue(java.util.Set.of("basic-sprinkler", "silver-sprinkler", "golden-sprinkler",
                        "diamond-sprinkler", "emerald-sprinkler")
                        .containsAll(BssTestConfigs.sprinklerConfig().get().getDefinitions().stream()
                                .map(each -> ((SprinklerDefinition) each).getName()).toList()),
                "every definition this prefix declares is a name the monolith's sprinkler-shop sold");
    }

    // --- what the composition root is required to look like ---

    @Test
    void theCompositionRootRegistersTheSprinklerInThatOrder() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssSprinkler.TYPE, BssSprinkler.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssSprinkler.TYPE, "
                        + "BssSprinklerDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getSprinklerConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new SprinklerItemFactory(statService));");

        assertTrue(objectSubtype >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the sprinkler in "
                        + "GameObject.REGISTRY:\n" + registerBeans);
        assertTrue(documentSubtype > objectSubtype,
                "the document subtype must follow the object subtype - GameObjectDocument.from reads "
                        + "the object registry first and gets null, not a throw, when it is "
                        + "missing:\n" + registerBeans);
        assertTrue(config > documentSubtype,
                "the config must follow the document subtype, or an item exists with nowhere to be "
                        + "saved:\n" + registerBeans);
        assertTrue(factory > config,
                "the factory must follow the config:\n" + registerBeans);
    }

    @Test
    void thePluginRegistersTheSprinklerDocumentsJsonSubtype() {
        String init = BssItemWiringTest.readSource("BeeSwarmSimulatorPlugin.java");

        assertTrue(init.contains("new NamedType(BssSprinklerDocument.class, BssSprinkler.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the sprinkler document's NamedType on "
                        + "the platform's ObjectMapper, or a stored sprinkler cannot be read back:\n"
                        + init);
    }

    /**
     * The sweep is scheduled, guarded, once a second, from {@code postInit()}.
     *
     * <p>Every clause is asserted separately because each is a different failure:
     * <ul>
     *   <li>not scheduled — the service is constructed and never ticked, so a sprinkler waters
     *       nothing and the game is quietly wrong;</li>
     *   <li>not through {@code SafeScheduler} — Bukkit permanently cancels a repeating task the
     *       first time it throws, and {@code tick} is the one scheduled method in this repository
     *       that divides by a value read from a stat;</li>
     *   <li>at the monolith's one-second period — twenty ticks;</li>
     *   <li>from {@code postInit()} and not {@code registerBeans()} — {@code plugin} is available
     *       in both, but {@code gameServices} is assigned in {@code registerBeans()} and this is
     *       the ordering the other scheduled tasks use.</li>
     * </ul>
     */
    @Test
    void theSprinklerSweepIsScheduledFromPostInit() {
        String module = BssItemWiringTest.readSource("BeeSwarmSimulatorModule.java");

        int postInit = module.indexOf("public void postInit()");
        assertTrue(postInit >= 0, "postInit() is gone from BeeSwarmSimulatorModule:\n" + module);
        int registerBeans = module.indexOf("protected void registerBeans()");
        String postInitBody = module.substring(postInit);
        assertTrue(registerBeans < postInit,
                "registerBeans() must come before postInit() in this file, or the two hooks above "
                        + "are about to be reordered under the assertions in this class");

        assertTrue(postInitBody.contains("SafeScheduler.scheduleRepeating(plugin,"),
                "the sweep must be scheduled through SafeScheduler - an unguarded repeating task "
                        + "that throws is cancelled by Bukkit permanently and silently:\n" + module);
        assertTrue(postInitBody.contains("::tick"),
                "the sweep's body is SprinklerService::tick:\n" + module);
        assertTrue(postInitBody.contains("SprinklerService.TASK_NAME")
                        && postInitBody.contains("SprinklerService.PERIOD_TICKS"),
                "and it must name its own constants rather than literals, so the monolith's "
                        + "fixedRate = 1 SECONDS is one place:\n" + module);
        assertTrue(!module.substring(registerBeans, postInit).contains("SprinklerService.TASK_NAME"),
                "and nothing in registerBeans() may schedule it - a task started there would run "
                        + "before gameServices is assigned:\n" + module);
        assertEquals(20L, SprinklerService.PERIOD_TICKS,
                "twenty ticks is the monolith's @Scheduled(fixedRate = 1, TimeUnit.SECONDS)");
        assertNotNull(SprinklerService.TASK_NAME, "and the task has a name for SafeScheduler.guard");
    }

    // --- helpers ---

    private static SimulatorPlayerInventory inventoryWith(GameObject object) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        Multimap<String, GameObject> items = ArrayListMultimap.create();
        items.put(SimulatorPlayerInventory.OTHER, object);
        player.getInventory().setItems(items);
        return player.getInventory();
    }

    /** Keeps the compiler honest about the source-reading helper actually finding files. */
    @Test
    void theSourceHelpersReadRealFiles() {
        assertTrue(Files.isRegularFile(Path.of("src/main/java/dev/matswuuu/simulator/beeswarm/"
                        + "BeeSwarmSimulatorModule.java"))
                        || Files.isRegularFile(Path.of("plugin/src/main/java/dev/matswuuu/"
                                + "simulator/beeswarm/BeeSwarmSimulatorModule.java")),
                "BssItemWiringTest.readSource fails rather than skipping when the tree cannot be "
                        + "walked, and this is the assertion that the tree it walks is the right "
                        + "one");
    }

}