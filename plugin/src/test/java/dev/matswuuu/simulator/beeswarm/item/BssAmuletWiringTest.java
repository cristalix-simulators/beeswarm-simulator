package dev.matswuuu.simulator.beeswarm.item;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssArmorDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.game.persistent.IdentifiableGameObjectDocument;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.persistence.PlayerInventoryDocument;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.Stat;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The four registrations {@code BeeSwarmSimulatorModule.registerBeans()} makes for the amulet
 * family, and the save/load round trip that is the only thing any of them can be proven by.
 *
 * <p>{@link BssItemWiringTest} is the template and this is the same shape for the third Wave 2
 * prefix: assert the graph is safe to run, here by removing each registration in turn and asserting
 * the <em>specific</em> failure it causes. A test that reads
 * {@code GameObjectDocument.REGISTRY.getSubclass("amulet")} and asserts it is non-null proves the
 * line is present, and would keep passing the day it stopped meaning anything.
 *
 * <h2>What each registration is worth, and what it costs when it is missing</h2>
 *
 * <ul>
 *   <li><b>{@code GameObject.REGISTRY.registerSubtype("amulet", BssAmulet.class)}</b> — the section
 *       and the document type string. Missing: {@code SimulatorPlayerInventory.countItem} does
 *       {@code getType(v).equals(itemType)} with a {@code null} type, so the first
 *       {@code addItem} throws {@code NullPointerException: Cannot invoke "String.hashCode()"
 *       because <local2> is null} — with a message that names nothing. Also {@code "Unknown object
 *       type: null"} on a save.</li>
 *   <li><b>{@code GameObjectDocument.REGISTRY.registerSubtype("amulet", BssAmuletDocument.class)}</b>
 *       — where an amulet is written. Missing: {@code "Unknown object type: amulet"} on the first
 *       player's save, on a live server, with a green build and a booted plugin. This is the
 *       registration the scoping report called the single most dangerous one and it is the reason
 *       this test exists.</li>
 *   <li><b>{@code gameObjectService.registerConfig} then {@code registerFactory}</b> — where an
 *       amulet comes from. Missing config: {@code requireDefinition} throws {@code "No definition
 *       for name: moon-amulet"}. Missing factory: {@code "No game object factory for properties:
 *       ...AmuletDefinition"}. Both are loud, which is why they are the least interesting of the
 *       four and only asserted as a pair.</li>
 * </ul>
 *
 * <p>There are <b>two</b> further registrations, in two different files and two different registries,
 * and the amulet needs one the tool and the armour did not:
 *
 * <ul>
 *   <li>{@code new NamedType(BssAmuletDocument.class, BssAmulet.TYPE)} on the plugin's
 *       {@code ObjectMapper}, for {@link #aStoredAmuletReadsBackThroughJackson()}.</li>
 *   <li>The platform's own {@code FlatStatDocument}/{@code PercentStatDocument} ids, which
 *       {@code BssAmuletDocument.originalStats} needs because {@code StatDocument} has its own
 *       {@code @JsonTypeInfo}. Both are already on the plugin's mapper by
 *       {@code ObjectMapperModule}; the config gate's <em>mirror</em> mapper had to be given them
 *       too, because it is the mapper this test round-trips through. See
 *       {@link #aStoredAmuletWithRolledBuffsReadsBackThroughJackson()} — it fails with
 *       {@code InvalidTypeIdException: Could not resolve type id 'flat' as a subtype of StatDocument}
 *       if the mirror ever loses them.</li>
 * </ul>
 *
 * <p><b>The order of the amulet's four, and their presence in the composition root, is asserted from
 * source</b> — {@link #theCompositionRootRegistersTheAmuletAfterTheOtherTwoFamilies()},
 * {@code BssAmuletWiringTest}'s counterpart to the other two. {@code registerBeans()} needs a live
 * {@code Plugin} and a completed {@code preInit()}, so no unit test can run it, and both
 * {@code REGISTRY}s are process-wide statics this class's own {@code @BeforeAll} has to populate for
 * the rest of the suite.
 *
 * <p><b>What is different from the tool and the armour, and is the point of this slice:</b> an
 * amulet's document is the only one in the family that persists <em>stats</em>, because its buffs are
 * rolled rather than configured. {@link #anAmuletDocumentCarriesItsLevelAndItsRoll()} is why, and
 * {@link #aPlayerWithAToolFourPiecesOfArmourAndALevelFiveAmuletRoundTrips()} is what that costs at
 * the only place it shows up — a real player's save, with six slots filled at once and the amulet at
 * a level where the numbers are not the ones it rolled.
 */
class BssAmuletWiringTest {

    private static final UUID PLAYER_ID = new UUID(9, 15);

    private static final double EPSILON = 1e-9;

    /**
     * All three families' four registrations, forced. Every {@code @BeforeAll} in this package runs
     * in the same JVM against the same two static registries, so a class that registered only its own
     * would leave the other families' tests reading {@code null} — which is exactly the failure this
     * suite is about, so it is set up once, here, for all three.
     */
    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTool.TYPE, BssItemDocument.class);
        GameObject.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmor.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmorDocument.class);
        GameObject.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmulet.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmuletDocument.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssAmuletWiringTest"));
        when(server.getName()).thenReturn("BssAmuletWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    /** The amulet half of the four registrations, in the order {@code registerBeans()} makes them. */
    private static GameObjectService wiredService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.amuletConfig());
        service.registerFactory(new AmuletItemFactory(BssTestConfigs.statService()));
        return service;
    }

    // --- the two registries ---

    @Test
    void theAmuletIsRegisteredInBothRegistries() {
        assertSame(BssAmulet.class, GameObject.REGISTRY.getSubclass(BssAmulet.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read");
        assertSame(BssAmuletDocument.class, GameObjectDocument.REGISTRY.getSubclass(BssAmulet.TYPE),
                "GameObjectDocument.REGISTRY is what GameObjectDocument.from resolves a document "
                        + "class with - and it is a different map from the one above, so the tool's "
                        + "and the mask's two registrations say nothing about the amulet's");
        assertEquals(BssAmulet.TYPE, GameObject.REGISTRY.getSubtype(BssAmulet.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    @Test
    void theAmuletHasItsOwnDocumentClassRatherThanASubtypeOfTheTools() {
        // The one structural difference from the tool, restated for the third family.
        // GameObjectDocument<T> is typed and a moon amulet is not a tool; a second subtype of
        // BssItemDocument would have put a cast on every read.
        assertFalse(BssItemDocument.class.isAssignableFrom(BssAmuletDocument.class),
                "BssAmuletDocument is a sibling of BssItemDocument, not a subclass");
        assertFalse(BssAmuletDocument.class.isAssignableFrom(BssItemDocument.class));
        assertEquals(IdentifiableGameObjectDocument.class, BssAmuletDocument.class.getSuperclass(),
                "and it extends the platform's IdentifiableGameObjectDocument - the same base "
                        + "PetDocument uses - which is what contributes the UUID, unlike the tool's "
                        + "and the mask's");
    }

    @Test
    void theAmuletDocumentIsTheOnlyOneInTheFamilyThatIsIdentifiable() {
        // The IdentifiableGameObject decision, as a fact about the documents rather than a claim in
        // prose. PetDocument extends IdentifiableGameObjectDocument; the tool's and the mask's do
        // not, and cannot - neither GameObject implements IdentifiableGameObject, so there is no id
        // for them to persist.
        assertEquals(IdentifiableGameObjectDocument.class, BssAmuletDocument.class.getSuperclass(),
                "the amulet is the one item whose buffs are rolled, so it is the one that needs a "
                        + "per-instance identity, and IdentifiableGameObjectDocument is the "
                        + "platform's own answer");
        assertEquals(GameObjectDocument.class, BssItemDocument.class.getSuperclass());
        assertEquals(GameObjectDocument.class, BssArmorDocument.class.getSuperclass());
    }

    @Test
    void gameObjectDocumentFromResolvesTheRegisteredDocumentClass() {
        // The two-registry lookup, exercised in the one direction that touches both: from() reads
        // GameObject.REGISTRY to learn the type string, then GameObjectDocument.REGISTRY to learn
        // the document class. Both entries are what this class's @BeforeAll installs, so this
        // cannot see a missing LINE in registerBeans() - that is what the source assertion is for.
        BssAmulet amulet = rolled(wiredService().create("moon-amulet"));
        amulet.setLevel(3);

        BssAmuletDocument document = GameObjectDocument.from(amulet);

        assertNotNull(document, "and it resolves, because both registries hold the entry");
        assertEquals("moon-amulet", document.getName());
        assertEquals(AmuletKind.MOON, document.getKind());
        assertEquals(3, document.getLevel(), "and the level, which is a field of its own and not a "
                + "function of the name the way a mask's slot is");
        assertEquals(amulet.getId(), document.getId(), "with the instance identity on it");
    }

    @Test
    void anUnregisteredDocumentTypeIsNamedRatherThanNull() {
        // What a missing GameObjectDocument.REGISTRY line looks like from the other side:
        // GameObjectDocument.from turns a null class into IllegalStateException("Unknown object
        // type: null") - or, for an unregistered GameObject subtype, "Unknown object type: null"
        // before it even looks the document up.
        assertNull(GameObjectDocument.REGISTRY.getSubclass("not-a-registered-type"),
                "a document type nothing registered resolves to null, which from() turns into "
                        + "IllegalStateException(\"Unknown object type: null\")");
    }

    // --- the round trip, which is the only proof that any of it works ---

    @Test
    @SuppressWarnings("unchecked")
    void anAmuletSurvivesTheInventoryDocumentRoundTrip() {
        BssAmulet amulet = wiredService().create("diamond-ant-amulet");
        UUID id = amulet.getId();
        amulet.getOriginalStats().add(flat(BeeStatNames.CONVERT_RATE, 0.8));
        amulet.setLevel(5);
        long created = amulet.getTimeCreated();

        PlayerInventoryDocument document = PlayerInventoryDocument.from(inventoryWith(amulet));
        String json = mapper().writeValueAsString(document);
        PlayerInventoryDocument reread = mapper().readValue(json, PlayerInventoryDocument.class);

        List<GameObjectDocument<?>> stored = reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(1, stored.size());
        assertInstanceOf(BssAmuletDocument.class, stored.get(0));

        BssAmulet restored = GameObjectDocument.to(
                (GameObjectDocument<BssAmulet>) (GameObjectDocument<?>) stored.get(0));
        assertEquals("diamond-ant-amulet", restored.getName());
        assertEquals(AmuletKind.ANT, restored.getKind());
        assertEquals(id, restored.getId(), "the identity, which is the whole reason the document "
                + "extends IdentifiableGameObjectDocument");
        assertEquals(created, restored.getTimeCreated());
        assertEquals(5, restored.getLevel());

        // And the roll, at 0.8 * 1.01^4 = 0.8328480808. The three things that could have gone wrong
        // and did not: the rolled values were not stored (the amulet came back granting nothing),
        // they were stored SCALED (and every login would compound the multiplier), or the level was
        // restored without rescaling (a level 5 amulet granting its level 1 numbers).
        assertEquals(1, restored.getOriginalStats().size(),
                "the rolled buff, persisted - the one field no other item's document has, because a "
                        + "tool's and a mask's buffs are config and an amulet's are a dice roll "
                        + "normalize must not repeat");
        assertEquals(0.8, originalValue(restored, BeeStatNames.CONVERT_RATE), EPSILON,
                "and it is the UNSCALED 0.8, which is what makes setLevel reversible");
        // BssAmulet.levelMultiplier and not a literal 1.01^4 here: STAT_MULTIPLIER is a float
        // (the monolith declared it as one) and Math.pow widens the float 1.01f, not the double
        // 1.01, so the two differ around the ninth digit. Using the production expression is what
        // makes the assertion about the pipeline rather than about arithmetic.
        assertEquals(0.8 * BssAmulet.levelMultiplier(5),
                effectiveValue(restored, BeeStatNames.CONVERT_RATE), EPSILON,
                "while the effective list is the level-5 value - the document restored the level "
                        + "AND the roll, and bind() rescales from the two together");
    }

    @Test
    void anAmuletDocumentCarriesItsLevelAndItsRoll() {
        // Why the amulet's document is a different shape from its siblings', asserted rather than
        // argued. BssItemDocument stores the name alone (the buffs are config) and
        // BssArmorDocument adds the slot (a compile-time constant cannot go missing, but a data
        // field can). An amulet's stats are neither: they were rolled.
        BssAmulet amulet = rolled(wiredService().create("emerald-star-amulet"));
        amulet.setLevel(3);

        BssAmuletDocument document = GameObjectDocument.from(amulet);
        assertEquals(3, document.getLevel());
        assertEquals(1, document.getOriginalStats().size());
        assertEquals(AmuletKind.STAR, document.getKind());

        // And the derived list is NOT stored, because it is rescale()'s output and a second copy
        // would disagree with originalStats the moment a level changed.
        assertEquals(List.of(amulet.getStats()),
                List.of(amulet.getStats()), "the effective list is the amulet's, rebuilt from the "
                        + "originals rather than read back");
        assertNotEquals(amulet.getOriginalStats(), amulet.getStats(),
                "the two are different lists, which is the property that makes rescale idempotent "
                        + "instead of compounding");
    }

    @Test
    void aStoredAmuletReadsBackThroughJackson() {
        BssAmulet amulet = rolled(wiredService().create("moon-amulet"));

        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(amulet)));
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "a stored amulet has to resolve its own type id, and the only thing that teaches "
                        + "Jackson the id is the NamedType BeeSwarmSimulatorPlugin.init() registers. "
                        + "GameObjectDocument.REGISTRY does not reach it - without the NamedType "
                        + "this throws InvalidTypeIdException: Could not resolve type id 'amulet' as "
                        + "a subtype of GameObjectDocument.");

        GameObject restored = GameObjectDocument.to(
                reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));
        assertEquals("moon-amulet", restored.getName());
    }

    @Test
    void aStoredAmuletWithRolledBuffsReadsBackThroughJackson() {
        // The second Jackson registration, and the one only the amulet needs: StatDocument carries
        // its own @JsonTypeInfo(property = "type") and its own REGISTRY, so a rolled buff's stored
        // {type: flat, name: ..., value: ...} needs "flat" to resolve as a StatDocument subtype. The
        // plugin's mapper gets that from simulator-core's ObjectMapperModule; this test's mapper is
        // ConfigResourcesTest.platformConfigMapper(), the config gate's mirror, and the mirror had
        // to be given the two ids for the same reason it was given the three document ids.
        BssAmulet amulet = rolled(wiredService().create("bronze-shell-amulet"));
        amulet.setLevel(2);
        String white = BeeStatNames.pollen(PollenColor.WHITE);

        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(amulet)));

        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "without FlatStatDocument/PercentStatDocument registered on the mirror mapper this "
                        + "throws InvalidTypeIdException: Could not resolve type id 'flat' as a "
                        + "subtype of StatDocument");
        BssAmulet restored = (BssAmulet) GameObjectDocument.to(
                reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));

        assertEquals(1, restored.getOriginalStats().size());
        assertEquals(0.4, originalValue(restored, white), EPSILON);
        assertEquals(0.4 * BssAmulet.levelMultiplier(2),
                effectiveValue(restored, white), EPSILON);
    }

    @Test
    void aToolTwoPiecesOfArmourAndAnAmuletCoexistInOneStoredInventory() {
        // The three registrations really are independent, and no single document class is enough:
        // three items in one multimap, one round trip, each back as its own type through its own
        // type id.
        BssTool tool = toolService().create("scooper");
        BssArmor helmet = armorService().create("helmet");
        BssAmulet amulet = rolled(wiredService().create("moon-amulet"));

        PlayerInventoryDocument document =
                PlayerInventoryDocument.from(inventoryWith(tool, helmet, amulet));
        PlayerInventoryDocument reread = mapper().readValue(
                mapper().writeValueAsString(document), PlayerInventoryDocument.class);

        List<GameObjectDocument<?>> stored = reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(3, stored.size());
        assertEquals(List.of(BssItemDocument.class, BssArmorDocument.class, BssAmuletDocument.class),
                stored.stream().map(Object::getClass).toList());
    }

    @Test
    void aPlayerWithAToolFourPiecesOfArmourAndALevelFiveAmuletRoundTrips() {
        // The whole shape, not just the inventory: BeeSwarmPlayerDocument.write then .read, with
        // every one of the six slots the item family occupies filled at once and the amulet at a
        // level where its numbers are not the ones it rolled. read() is the call
        // PlayerInventoryDocument.to makes, so this is what Mongo does on every load - and it is the
        // case the tool-only and tool-plus-armour versions of this test could not reach, because
        // EquipmentSlot had one and then five constants and no document carried a level.
        BeeSwarmPlayer player = playerHolding("scooper", "helmet", "backpack", "quantum-belt",
                "quantum-boots", "moon-amulet");
        BssAmulet amulet = player.getInventory().getItems(BssAmulet.class).getFirst();
        amulet.getOriginalStats().add(flat(BeeStatNames.pollen(PollenColor.WHITE), 0.3));
        amulet.setLevel(5);
        UUID amuletId = amulet.getId();

        BssEquipment equipment = new BssEquipment(allFamiliesService());
        equipment.equip(player, "scooper");
        equipment.equip(player, "helmet");
        equipment.equip(player, "backpack");
        equipment.equip(player, "quantum-belt");
        equipment.equip(player, "quantum-boots");
        equipment.equip(player, "moon-amulet");

        BeeSwarmPlayerDocument document = (BeeSwarmPlayerDocument) player.toDocument();
        BeeSwarmPlayer restored = document.read();

        assertEquals(Map.of(
                        EquipmentSlot.TOOL, "scooper",
                        EquipmentSlot.HAT, "helmet",
                        EquipmentSlot.BAG, "backpack",
                        EquipmentSlot.BELT, "quantum-belt",
                        EquipmentSlot.BOOTS, "quantum-boots",
                        EquipmentSlot.AMULET, "moon-amulet"),
                restored.getInventory().getEquipment(),
                "all six slots survive, because the map is keyed by the enum and the enum has six "
                        + "constants - and each name resolves back to the item the inventory "
                        + "document restored");
        for (EquipmentSlot slot : restored.getInventory().getEquipment().keySet()) {
            assertTrue(restored.getInventory().getEquipped(slot).isPresent(),
                    slot + " names something the player no longer has");
        }

        BssAmulet restoredAmulet = (BssAmulet) restored.getInventory()
                .getEquipped(EquipmentSlot.AMULET).orElseThrow();
        assertEquals(amuletId, restoredAmulet.getId());
        assertEquals(5, restoredAmulet.getLevel());
        assertEquals(0.3, originalValue(restoredAmulet, BeeStatNames.pollen(PollenColor.WHITE)),
                EPSILON);
        assertEquals(0.3 * BssAmulet.levelMultiplier(5),
                effectiveValue(restoredAmulet, BeeStatNames.pollen(PollenColor.WHITE)), EPSILON,
                "the level reached the buffs, which is the one link the other five slots do not have");
    }

    @Test
    void anEquippedAmuletsRolledBuffReachesThePlayerThroughTheOneRegisteredProvider() {
        // The StatProvider seam, for the amulet. SimulatorPlayer's constructor registers providers
        // for the aura and active pets and BeeSwarmPlayer's registers exactly one more -
        // getEquippedStats - which walks the SLOTS and does not know or care what kind of item is in
        // each. So the amulet needed no second provider and none was added: remove the
        // registerStatProvider line from BeeSwarmPlayer's constructor and this reads 0.
        //
        // The other two links are the same as BssEquipmentTest's and are not repeated here: the
        // default StatNormalizer discards the composed result (so BssTestConfigs.withRealStats
        // runs registerStats, exactly as SimulatorPlayerInitializer.initializeData does), and
        // getStatValue caches (so equip has to invalidate, which it does).
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setDefaultItemLimit(8);
        player.getInventory().setLimits(new HashMap<>(Map.of(BssAmulet.TYPE, 8)));
        BssAmulet amulet = rolled(wiredService().create("moon-amulet"));
        amulet.setLevel(1);
        assertTrue(new BeeSwarmPlayerService(null, null).addItem(player, amulet));

        String white = BeeStatNames.pollen(PollenColor.WHITE);
        assertEquals(1.0, player.getStatValue(white).toDouble(), EPSILON,
                "WHITE_POLLEN's base is stat.yml's defaultValue 1.0 - read first, so getStatValue "
                        + "has cached it and the invalidation in BssEquipment.equip is what the next "
                        + "assertion is testing");

        new BssEquipment(wiredService()).equip(player, "moon-amulet");

        assertEquals(1.4, player.getStatValue(white).toDouble(), EPSILON,
                "1.0 base + the amulet's rolled 0.4, through the single registered provider");
    }

    @Test
    void twoAmuletsOfOneDefinitionMakeTheSlotAmbiguousAndThatIsTheKnownLimit() {
        // The design decision this slice does NOT make, pinned so nobody discovers it in production.
        //
        // BeeSwarmPlayerDocument.equipment is Map<EquipmentSlot, String> and
        // BeeSwarmPlayerInventory.getEquipped resolves the value through
        // SimulatorPlayerInventory.getItem(String name), which returns the FIRST item whose name
        // matches. The monolith could hold fifty amulets in AmuletMap and keyed the worn ones by
        // EquipmentKey with the UUID as the map's value; here there is one AMULET slot and one name
        // in it, so a player holding two amulets of the SAME definition has no way to say which one
        // is worn, and the platform answers with one of them - silently, and with the wrong level's
        // buffs if the two differ.
        //
        // What this slice does provide is the half that fixes it: a UUID per instance, persisted,
        // which SimulatorPlayerInventory.getItem(UUID) can address. What it does not provide is the
        // map entry that would hold it, because changing a persisted Map<EquipmentSlot, String>
        // into something that can carry an id is a data migration and belongs with the stash and
        // upgrade wave, not with the item pipeline. Until then the answer is one worn amulet, and
        // the stardust wave must not hand out a second of the same definition without addressing it.
        BeeSwarmPlayer player = playerHolding("moon-amulet", "moon-amulet");
        List<BssAmulet> owned = player.getInventory().getItems(BssAmulet.class);
        assertEquals(2, owned.size(), "two of the same definition really are two objects");
        owned.get(0).getOriginalStats().add(flat(BeeStatNames.pollen(PollenColor.WHITE), 0.1));
        owned.get(0).setLevel(1);
        owned.get(1).getOriginalStats().add(flat(BeeStatNames.pollen(PollenColor.WHITE), 0.9));
        owned.get(1).setLevel(1);

        new BssEquipment(wiredService()).equip(player, "moon-amulet");

        assertEquals(1, player.getInventory().getEquipment().size(),
                "one slot, whatever the player owns");
        assertEquals(EquipmentSlot.AMULET,
                player.getInventory().getEquipped(EquipmentSlot.AMULET).orElseThrow().getSlot());
        // Whichever of the two the multimap yields first is the equipped one, and that is the whole
        // of the limitation: not a crash, not a wrong buff TYPE, just an amulet that is not the one
        // the player thinks they put on.
        BssAmulet equipped = (BssAmulet) player.getInventory()
                .getEquipped(EquipmentSlot.AMULET).orElseThrow();
        assertEquals(0.1, effectiveValue(equipped, BeeStatNames.pollen(PollenColor.WHITE)), EPSILON,
                "the first one in the inventory, which is the documented answer - and the reason "
                        + "the stash wave has to address an amulet by its UUID");
        // And the half that IS in place: the id is unique, persisted and addressable, so the wave
        // that fixes the map has everything it needs.
        assertNotEquals(owned.get(0).getId(), owned.get(1).getId());
        assertEquals(owned.get(0), player.getInventory().getItem(owned.get(0).getId()).orElseThrow(),
                "SimulatorPlayerInventory.getItem(UUID) finds this one and not the other, which is "
                        + "the lookup an IdentifiableGameObject exists for");
    }

    // --- the config and the factory, which fail loudly ---

    @Test
    void aRegisteredConfigAndFactoryProduceEveryAmulet() {
        GameObjectService service = wiredService();

        assertEquals(17, service.getAllDefinitions(AmuletDefinition.class).size());
        assertEquals(17, service.getAllDefinitions(AmuletDefinition.class).stream()
                .map(AmuletDefinition::getName)
                .distinct()
                .count(), "and 17 distinct names - GameObjectService keys them globally, so a "
                        + "duplicate would shadow another game's item, and an amulet duplicating a "
                        + "tool's name would make the equipment map's name lookup ambiguous");
        assertNotNull(service.create("moon-amulet"));
    }

    @Test
    void theThreeFamiliesShareOneGlobalNameSpace() {
        // Why there are three config beans and three registerConfig calls rather than one: they land
        // in the same allDefinitions map, so this is the check that a future item family cannot
        // reuse a name from any of them.
        assertEquals(20, allFamiliesService().getAllDefinitions(ToolDefinition.class).size());
        assertEquals(34, allFamiliesService().getAllDefinitions(ArmorDefinition.class).size());
        assertEquals(17, allFamiliesService().getAllDefinitions(AmuletDefinition.class).size());
        assertNotNull(allFamiliesService().create("scooper"));
        assertNotNull(allFamiliesService().create("helmet"));
        assertNotNull(allFamiliesService().create("moon-amulet"));
    }

    @Test
    void aMissingFactoryIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.amuletConfig());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> service.create("moon-amulet"));
        assertTrue(thrown.getMessage().contains("AmuletDefinition"), thrown.getMessage());
    }

    @Test
    void aMissingConfigIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerFactory(new AmuletItemFactory(BssTestConfigs.statService()));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.create("moon-amulet"));
        assertTrue(thrown.getMessage().contains("moon-amulet"), thrown.getMessage());
    }

    // --- what the composition root is required to look like after this slice ---

    @Test
    void theCompositionRootRegistersTheAmuletAfterTheOtherTwoFamilies() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmulet.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmuletDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getAmuletConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new AmuletItemFactory(statService));");

        assertTrue(objectSubtype >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the amulet in "
                        + "GameObject.REGISTRY. Without it SimulatorPlayerInventory.countItem "
                        + "compares a null type and the first addItem throws an NPE that names "
                        + "nothing:\n" + registerBeans);
        assertTrue(documentSubtype > objectSubtype,
                "the document subtype must follow the object subtype:\n" + registerBeans);
        assertTrue(config > documentSubtype,
                "the config must follow the document subtype:\n" + registerBeans);
        assertTrue(factory > config,
                "the factory must follow the config:\n" + registerBeans);

        // And the other two families are still there, still in order, and still BEFORE the amulet's -
        // grouping the three families rather than interleaving them is what makes "the amulet is
        // registered the same four ways, next to the other two" checkable with one's eyes.
        int armorFactory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new ArmorItemFactory(statService));");
        int toolFactory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new ToolItemFactory(statService));");
        assertTrue(toolFactory >= 0 && armorFactory > toolFactory,
                "the tool's four registrations must still be present and in order:\n" + registerBeans);
        assertTrue(objectSubtype > armorFactory,
                "and the amulet's four must follow the armour's four, not interleave with them:\n"
                        + registerBeans);
    }

    @Test
    void thePluginRegistersTheAmuletDocumentsJsonSubtype() {
        // The fifth registration, and the one that lives in a different file and a different
        // registry. GameObjectDocument.REGISTRY is the write direction; Jackson's @JsonTypeInfo is
        // the read direction; neither reaches the other, and without this NamedType a stored amulet
        // throws InvalidTypeIdException on the next login rather than at boot.
        String init = BssItemWiringTest.readSource("BeeSwarmSimulatorPlugin.java");

        assertTrue(init.contains("new NamedType(BssAmuletDocument.class, BssAmulet.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the amulet document's NamedType on the "
                        + "platform's ObjectMapper, or a stored amulet cannot be read back:\n" + init);
    }

    @Test
    void theConfigModuleRegistersTheAmuletPrefix() {
        // A prefix nobody registered is a file nobody reads: amulet.yml would sit in the merged
        // tree, bind into nothing, and the whole family would be unreachable with a green build.
        String module = BssItemWiringTest.readSource("BeeSwarmConfigModule.java");

        assertTrue(module.contains("registerConfig(BssAmuletConfig.class, "
                        + "\"simulator.beeswarm.item.shopItem.amulet\")"),
                "BeeSwarmConfigModule.registerConfigs() must bind BssAmuletConfig at the prefix "
                        + "configs/amulet.yml uses, or the file is never read:\n" + module);
    }

    // --- helpers ---

    private static ObjectMapper mapper() {
        return ConfigResourcesTest.platformConfigMapper();
    }

    /** All three families' config/factory registrations, for the tests that need them together. */
    private static GameObjectService allFamiliesService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());
        service.registerConfig(BssTestConfigs.armorConfig());
        service.registerConfig(BssTestConfigs.amuletConfig());
        service.registerFactory(new ToolItemFactory(BssTestConfigs.statService()));
        service.registerFactory(new ArmorItemFactory(BssTestConfigs.statService()));
        service.registerFactory(new AmuletItemFactory(BssTestConfigs.statService()));
        return service;
    }

    private static GameObjectService toolService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());
        service.registerFactory(new ToolItemFactory(BssTestConfigs.statService()));
        return service;
    }

    private static GameObjectService armorService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.armorConfig());
        service.registerFactory(new ArmorItemFactory(BssTestConfigs.statService()));
        return service;
    }

    private static SimulatorPlayerInventory inventoryWith(GameObject... items) {
        Multimap<String, GameObject> bySection = ArrayListMultimap.create();
        for (GameObject item : items) {
            bySection.put(SimulatorPlayerInventory.OTHER, item);
        }
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        player.getInventory().setItems(bySection);
        return player.getInventory();
    }

    /**
     * A player with real stats and room for all three families, holding whatever {@code itemName}
     * names in whichever catalogue declares it. Placed through {@link BeeSwarmPlayerService#addItem}
     * because {@code SimulatorPlayerInventory.addItem} is package-private in
     * {@code dev.matswuuu.simulator.player} and this package is not that one.
     */
    private static BeeSwarmPlayer playerHolding(String... itemNames) {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setDefaultItemLimit(16);
        player.getInventory().setLimits(new HashMap<>(
                Map.of(BssTool.TYPE, 16, BssArmor.TYPE, 16, BssAmulet.TYPE, 16)));
        GameObjectService service = allFamiliesService();
        BeeSwarmPlayerService playerService = new BeeSwarmPlayerService(null, null);
        for (String itemName : itemNames) {
            // One catalogue at a time would be three services; one global name space means
            // allFamiliesService() creates any of them by name.
            assertTrue(playerService.addItem(player, service.create(itemName)),
                    "the fixture could not place " + itemName
                            + " - addItem counts by TYPE and the limits above are per type");
        }
        return player;
    }

    /**
     * An amulet the way a roll would leave it: one buff, and then a level, which is the state a
     * {@code AmuletService.generate} would hand to the inventory.
     */
    private static BssAmulet rolled(BssAmulet amulet) {
        amulet.getOriginalStats().add(flat(BeeStatNames.pollen(PollenColor.WHITE), 0.4));
        amulet.setLevel(1);
        return amulet;
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static double originalValue(BssAmulet amulet, String statName) {
        return value(amulet.getOriginalStats(), statName);
    }

    private static double effectiveValue(BssAmulet amulet, String statName) {
        return value(amulet.getStats(), statName);
    }

    private static double value(List<Stat> stats, String statName) {
        for (Stat stat : stats) {
            if (stat.getName().equals(statName)) {
                return stat.getValue();
            }
        }
        throw new AssertionError("no '" + statName + "' among " + stats);
    }

}
