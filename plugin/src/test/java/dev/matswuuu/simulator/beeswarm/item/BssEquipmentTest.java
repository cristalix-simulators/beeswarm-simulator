package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.StatService;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The buff reaches the player, and the three ways it could fail to.
 *
 * <p>Everything here is the seam between a config file and {@code getStatValue}, and every one of
 * its four links fails silently rather than loudly:
 *
 * <ol>
 *   <li><b>No StatProvider.</b> {@code SimulatorPlayer}'s constructor registers providers for the
 *       aura and active pets and for nothing else, so an equipped item that nobody registered
 *       contributes nothing at all and {@code getStatValue} returns the bare base. The provider
 *       here is registered by {@code BeeSwarmPlayer}'s own constructor — this class registers
 *       nothing itself, which is the point: remove that line and every assertion below sees the
 *       base value and fails.</li>
 *   <li><b>No stat normalizer.</b> {@code SimulatorPlayer}'s default {@code StatNormalizer} is
 *       {@code (stat, _) -> new BigNumber(stat.getValue())}, which returns the <b>base</b> value
 *       and throws the composed one away. A player that never had
 *       {@code StatService.registerStats} called therefore reads zero for every buff, silently.
 *       {@link BssTestConfigs#withRealStats} does what
 *       {@code SimulatorPlayerInitializer.initializeData} does, so this test is not accidentally
 *       asserting that composition does not happen.</li>
 *   <li><b>No cache invalidation.</b> {@code getStatValue} caches its composed value, so an equip
 *       that forgot to drop the cache would keep serving the pre-equip number until something else
 *       missed. {@link BssEquipment#equip} invalidates, and the first test reads the value
 *       <em>before</em> equipping to force a cache entry.</li>
 *   <li><b>A mismatched stat type.</b> {@code Stat.canMerge} compares {@code getClass()}, so a
 *       {@code PercentStat} granted for a stat {@code simulator.stat} declares {@code flat} is
 *       dropped with no exception, no log and no warning — a buff that does nothing, forever. That
 *       is the last test here, and it is the reason {@code item.yml}'s twelve {@code *_POLLEN}
 *       buffs are {@code flat}.</li>
 * </ol>
 *
 * <p>The tool is put in the inventory with {@link BeeSwarmPlayerService#addItem} rather than by
 * reaching into it, because {@code SimulatorPlayerInventory.addItem} is <b>package-private</b> in
 * {@code dev.matswuuu.simulator.player} and this package is not that one. That is the constraint
 * the whole item slice is built around, and {@link #theInventoryLimitIsTheReasonWeGoThroughTheService}
 * is what proves the sanctioned path is also the limiting one.
 *
 * <p>The tools here are hand-built rather than created from {@code item.yml}, because what is under
 * test is the equipment path, not the config: {@link BssItemDefinitionTest} owns "the shipped file
 * produces these stats", and duplicating it here would only give two places to update when a
 * balance number moves. The buff <em>types</em> are the shipped ones ({@code flat} for
 * {@code TOOL_SPEED}), so the merge behaviour exercised here is the merge behaviour production has.
 */
class BssEquipmentTest {

    private static final UUID PLAYER_ID = new UUID(7, 11);
    private static final double EPSILON = 1e-9;

    private static StatService statService;

    /**
     * Two global installations, both forced.
     *
     * <p><b>{@code GameObject.REGISTRY}.</b> Not decoration, and not merely about saving:
     * {@code SimulatorPlayerInventory.addItem} calls {@code countItem}, which does
     * {@code getType(v).equals(itemType)}, and {@code getType} is
     * {@code GameObject.REGISTRY.getSubtype(item.getClass())}. An unregistered class gives
     * {@code null} there, so the first {@code addItem} of an unregistered {@code GameObject}
     * throws {@code NullPointerException: Cannot invoke "String.hashCode()" because <local2> is
     * null} — with a message that names nothing. That is the <em>first</em> thing a missing
     * {@code registerSubtype} does, ahead of the {@code "Unknown object type: "} a save would
     * throw, and nothing in the composition root would have complained.
     *
     * <p><b>{@code Bukkit.setServer} and a {@code NotificationService}.</b>
     * {@code NotificationService} is a static singleton and
     * {@code SimulatorPlayerService.addItem} notifies the player when the inventory is full.
     * Without these the limit test would fail on a {@link NullPointerException} from
     * {@code NotificationService.INSTANCE} or from {@code Bukkit.getPlayer} rather than on the
     * limit, which would make it a test of the notification plumbing.
     *
     * <p>{@code Bukkit.setServer} is a global, one-way assignment: it logs a warning and returns if
     * a server is already registered, and there is no unset. The mock answers {@code getPlayer}
     * with null, which is the logged-out case {@code _send} already handles by queueing the
     * notification — so this is strictly more defined than the {@link NullPointerException} the
     * un-mocked call site throws, and no other test in this module reads a Bukkit static.
     */
    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);
        GameObject.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmulet.class);
        statService = BssTestConfigs.statService();

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssEquipmentTest"));
        when(server.getName()).thenReturn("BssEquipmentTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
        if (notificationService() == null) {
            new NotificationService(null);
        }
    }

    /** The singleton, read reflectively so this class does not depend on the server being absent. */
    private static NotificationService notificationService() {
        try {
            var field = NotificationService.class.getDeclaredField("INSTANCE");
            field.setAccessible(true);
            return (NotificationService) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read NotificationService.INSTANCE", e);
        }
    }

    /**
     * A player with the shipped {@code simulator.stat} registered and an inventory limit of
     * {@code limit} for the tool type. The stats come from the real catalogue, so
     * {@code TOOL_SPEED}'s base is stat.yml's {@code defaultValue: 0.0}.
     */
    private static BeeSwarmPlayer player(int limit) {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setDefaultItemLimit(limit);
        player.getInventory().setLimits(new HashMap<>(Map.of(BssTool.TYPE, limit)));
        return player;
    }

    private static BssEquipment equipment() {
        return new BssEquipment(new GameObjectService());
    }

    /** A tool as the factory would have built it, without needing a bound item config. */
    private static BssTool tool(String name, double toolSpeed) {
        BssTool tool = new BssTool();
        tool.setName(name);
        tool.setDisplayName(name);
        tool.setPattern("LINE");
        tool.getStats().add(flat(BeeStatNames.TOOL_SPEED, toolSpeed));
        tool.getStats().add(flat(BeeStatNames.PATCHES_COLLECT, 1.0));
        return tool;
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    // --- the link that has to exist: the StatProvider ---

    @Test
    void anEquippedToolAddsItsBuffToTheStatValue() {
        BeeSwarmPlayer player = player(4);
        give(player, tool("scooper", 800.0));
        // Read first, so getStatValue has cached the bare base. Without the invalidation in
        // BssEquipment.equip the assertion below would still see 0.
        assertEquals(0.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON);

        equipment().equip(player, "scooper");

        assertEquals(800.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON,
                "the tool's TOOL_SPEED is 800 and nothing else grants it");
    }

    @Test
    void theBaseValueItselfIsStatYmlsDefault() {
        // The other half of the assertion above: 800 is the tool's, not a base somebody set up for
        // the test. stat.yml declares TOOL_SPEED with defaultValue 0.0, maxValue 1000.
        BeeSwarmPlayer player = player(4);

        assertEquals(0.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON);
    }

    @Test
    void unequippingRemovesTheBuffAgain() {
        BeeSwarmPlayer player = player(4);
        give(player, tool("scooper", 800.0));
        BssEquipment equipment = equipment();

        equipment.equip(player, "scooper");
        assertEquals(800.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON);

        // Optional<BssItem>, since the armour slice: the slot can hold a tool or a piece of
        // armour and the method reports whichever it found.
        Optional<BssItem> removed = equipment.unequip(player, EquipmentSlot.TOOL);

        assertTrue(removed.isPresent());
        assertEquals("scooper", removed.get().getName());
        assertEquals(0.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON,
                "and the cache was dropped, so this is a re-read rather than the cached 800");
        assertTrue(player.getInventory().getEquipment().isEmpty());
    }

    @Test
    void everyBuffOfTheEquippedToolArrivesNotJustTheFirst() {
        BeeSwarmPlayer player = player(4);
        give(player, tool("quantum-collector", 700.0));
        equipment().equip(player, "quantum-collector");

        assertEquals(700.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON);
        assertEquals(1.0, player.getStatValue(BeeStatNames.PATCHES_COLLECT).toDouble(), EPSILON);
    }

    @Test
    void anOwnedButUnequippedToolGrantsNothing() {
        // The whole reason the equipment map exists rather than "every tool you own counts": the
        // monolith fired StativeEquippedEvent/StativeUnequippedEvent, so an owned-but-unworn item
        // contributed exactly zero.
        BeeSwarmPlayer player = player(4);
        give(player, tool("scooper", 800.0));

        assertEquals(0.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON);
        assertEquals(1, player.getInventory().getItems(BssTool.class).size(), "but it is owned");
    }

    @Test
    void equippingReplacesWhateverWasInTheSlot() {
        BeeSwarmPlayer player = player(8);
        give(player, tool("scooper", 800.0));
        give(player, tool("pulsar", 1000.0));
        BssEquipment equipment = equipment();

        equipment.equip(player, "scooper");
        equipment.equip(player, "pulsar");

        assertEquals(1000.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON,
                "not 1800 - one slot holds one tool, and the monolith's StativeUnequippedEvent "
                        + "path is what removed the first");
        assertEquals("pulsar", player.getInventory().getEquipment().get(EquipmentSlot.TOOL));
    }

    // --- the links that have to refuse ---

    @Test
    void aToolThePlayerDoesNotOwnCannotBeEquipped() {
        BeeSwarmPlayer player = player(4);

        assertTrue(equipment().equip(player, "scooper").isEmpty());
        assertTrue(player.getInventory().getEquipment().isEmpty());
    }

    @Test
    void aNullToolNameIsRefusedRatherThanThrown() {
        // A name from a payload, a command or a config is untrusted input.
        BeeSwarmPlayer player = player(4);

        assertTrue(equipment().equip(player, null).isEmpty());
    }

    @Test
    void anUnequippedSlotAnswersEmptyRatherThanThrowing() {
        BeeSwarmPlayer player = player(4);

        assertTrue(equipment().unequip(player, EquipmentSlot.TOOL).isEmpty());
        assertTrue(player.getInventory().getEquipped(EquipmentSlot.TOOL).isEmpty());
    }

    @Test
    void aSlotNamingAToolThePlayerLostAnswersEmptyRatherThanThrowing() {
        // The map holds a name, so a name that resolves to nothing is reachable: the tool was
        // consumed, or its config entry was removed. The honest answer is "the slot grants
        // nothing"; the alternative is an exception out of a stat read on a player's next swing.
        BeeSwarmPlayer player = player(4);
        player.getInventory().getEquipment().put(EquipmentSlot.TOOL, "removed-by-a-reload");

        assertTrue(player.getInventory().getEquipped(EquipmentSlot.TOOL).isEmpty());
        assertTrue(player.getInventory().getEquippedStats().isEmpty());
        assertEquals(0.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON);
    }

    @Test
    void anUnknownStatNameIsNamedRatherThanReadingZero() {
        BeeSwarmPlayer player = player(4);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> player.getStatValue("NO_SUCH_STAT"));
        assertTrue(thrown.getMessage().contains("NO_SUCH_STAT"), thrown.getMessage());
    }

    /**
     * The silent-drop trap, stated as a test rather than as prose in a config comment.
     *
     * <p>A {@code PercentStat} named {@code TOOL_SPEED} — which stat.yml declares {@code flat} — is
     * not an error. {@code getStatValue} sums the base and every provider stat for which
     * {@code baseStat.canMerge(providerStat)} holds, {@code canMerge} compares {@code getClass()},
     * and a mismatch returns false. So the bonus is skipped, no exception is thrown, nothing is
     * logged, and the player simply never gets the buff. This is why {@code item.yml} declares its
     * twelve {@code *_POLLEN} buffs {@code flat} rather than {@code percent}, and why
     * {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes} now includes the item
     * prefix.
     */
    @Test
    void aBuffOfTheWrongStatTypeIsDroppedWithoutAnyError() {
        BeeSwarmPlayer player = player(4);
        BssTool tool = new BssTool();
        tool.setName("percent-tool");
        PercentStat wrong = new PercentStat();
        wrong.setName(BeeStatNames.TOOL_SPEED);
        wrong.setValue(8.0);
        tool.getStats().add(wrong);
        give(player, tool);

        equipment().equip(player, "percent-tool");

        assertEquals(0.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON,
                "a PercentStat for a flat stat is dropped by Stat.canMerge - silently, which is "
                        + "the whole reason the type has to match in item.yml");
        // And the buff is still on the item, so the object graph is fine and only the merge failed.
        assertEquals(1, player.getInventory().getEquipped(EquipmentSlot.TOOL)
                .orElseThrow().getStats().size());
    }

    // --- the inventory limit, which is why addItem goes through the service ---

    @Test
    void theInventoryLimitIsTheReasonWeGoThroughTheService() {
        BeeSwarmPlayer player = player(1);
        BeeSwarmPlayerService playerService = new BeeSwarmPlayerService(null, null);

        assertTrue(playerService.addItem(player, tool("scooper", 800.0)),
                "the first tool fits");

        assertFalse(playerService.addItem(player, tool("scooper", 800.0)),
                "a second instance of the same name does not: SimulatorPlayerInventory.addItem "
                        + "counts the section and returns LIMIT_REACHED, and the service turns "
                        + "that into false plus a notification. Reaching into getItems(section) "
                        + "instead would have accepted it, and bypassed the limit entirely - "
                        + "which is why addItem being package-private is a constraint and not a "
                        + "nuisance.");
        assertEquals(1, player.getInventory().getItems(SimulatorPlayerInventory.OTHER, BssTool.class).size());
        assertEquals(1, player.getInventory().getLimit(BssTool.TYPE), "and the limit is what it is");
    }

    @Test
    void aToolLandsInTheOtherSection() {
        BeeSwarmPlayer player = player(4);

        give(player, tool("scooper", 800.0));

        // getSection has no case for "tool" in the platform's switch, so tools share OTHER with
        // every other unregistered GameObject type. That is deliberate: adding a fourth section
        // means editing simulator-core, which is a cross-repo change, and a section buys nothing a
        // type filter does not.
        assertEquals(SimulatorPlayerInventory.OTHER, player.getInventory().getSection(BssTool.TYPE));
        assertEquals(1, player.getInventory().getItems(SimulatorPlayerInventory.OTHER, BssTool.class).size());
    }

    @Test
    void aFullInventoryRefusesTheToolSoNothingCanBeEquipped() {
        BeeSwarmPlayer player = player(0);
        BeeSwarmPlayerService playerService = new BeeSwarmPlayerService(null, null);

        assertFalse(playerService.addItem(player, tool("scooper", 800.0)),
                "a limit of 0 refuses everything - this is the notification path, and the reason "
                        + "the test class installs a Bukkit server and a NotificationService");
        assertTrue(equipment().equip(player, "scooper").isEmpty());
        assertEquals(0.0, player.getStatValue(BeeStatNames.TOOL_SPEED).toDouble(), EPSILON);
    }

    // --- the equipment map itself ---

    @Test
    void theEquipmentMapHoldsNamesNotItems() {
        BeeSwarmPlayer player = player(4);
        give(player, tool("scooper", 800.0));

        equipment().equip(player, "scooper");

        assertEquals("scooper", player.getInventory().getEquipment().get(EquipmentSlot.TOOL),
                "the monolith's exact shape, Map<EquipmentKey, String>: the item already lives in "
                        + "the inventory, so a reference here would be a second path to one object");
    }

    @Test
    void theEquippedToolIsTheSameInstanceTheInventoryHolds() {
        BeeSwarmPlayer player = player(4);
        give(player, tool("scooper", 800.0));

        equipment().equip(player, "scooper");

        List<? extends GameObject> held = player.getInventory().getItems(BssTool.class);
        assertEquals(1, held.size());
        assertTrue(player.getInventory().getEquipped(EquipmentSlot.TOOL).orElseThrow() == held.get(0),
                "the slot resolves against the live inventory, not against a copy");
    }

    @Test
    void theSlotIsTheItemsOwnAndOnlyItsOwn() {
        // A slot is the item's own, so the map cannot disagree with the item in it - and after the
        // armour slice that is a statement about five constants rather than one, and after the
        // amulet slice about six. It was written when EquipmentSlot had exactly one constant; it is
        // now stronger, because "each slot belongs to exactly one type" cannot be checked while
        // there is only one type.
        assertEquals(EquipmentSlot.TOOL, new BssTool().getSlot(),
                "a tool's slot is a property of the type, and the only one it can have");
        assertEquals(EquipmentSlot.AMULET, new BssAmulet().getSlot(),
                "and an amulet's is a property of its type too - the monolith's six amulet "
                        + "EquipmentKeys became one constant and the kind became AmuletKind, so there "
                        + "is no such thing as an amulet equipped in the hat slot");
        assertEquals(EquipmentSlot.SPRINKLER, new BssSprinkler().getSlot(),
                "and a sprinkler's likewise - the monolith's Sprinkler constructor set "
                        + "part = EquipmentKey.SPRINKLER and BssSprinkler reproduces that as a "
                        + "final constant rather than a per-entry slot field");

        // Both halves of the armour question, stated as the two SETS rather than as a per-element
        // loop. The previous form was `slot != EquipmentSlot.TOOL`, which Task 19 genuinely
        // invalidated - AMULET is not TOOL and is not an armour slot - and whose replacement could
        // easily have been `slot != EquipmentSlot.TOOL && slot != EquipmentSlot.AMULET`, still a
        // negation that answers "false" for any seventh constant a later slice adds and so never
        // makes anyone look. Naming both sets means a new constant fails until it is put in one of
        // them, which is the same reason EquipmentSlot.isArmor() is an exhaustive switch.
        assertEquals(Set.of(EquipmentSlot.HAT, EquipmentSlot.BAG, EquipmentSlot.BELT,
                        EquipmentSlot.BOOTS),
                Arrays.stream(EquipmentSlot.values())
                        .filter(EquipmentSlot::isArmor)
                        .collect(Collectors.toSet()),
                "the armour slots are exactly the four BssArmor can declare, so BssArmorConfig's "
                        + "rejection of a TOOL or an AMULET slot is a rejection of the only two "
                        + "constants that are not armour slots");
        // The sprinkler joined the non-armour set with the sprinkler slice, so this is now a claim
        // about THREE constants rather than two, and it is stronger for it: an earlier revision of
        // this assertion could not fail for any edit that did not touch the armour, and the version
        // before THAT was the `slot != EquipmentSlot.TOOL` negation Task 19 genuinely invalidated.
        // The set has to be restated by name whenever a slot arrives, which is the point - a new
        // constant that nobody put in one of the two sets fails here rather than being classified
        // by an expression that answers "false" for it and so never makes anyone look.
        assertEquals(Set.of(EquipmentSlot.TOOL, EquipmentSlot.AMULET, EquipmentSlot.SPRINKLER),
                Arrays.stream(EquipmentSlot.values())
                        .filter(slot -> !slot.isArmor())
                        .collect(Collectors.toSet()),
                "and the non-armour slots are exactly TOOL, AMULET and SPRINKLER - the three item "
                        + "types that are not armour, which the equipment map treats identically: "
                        + "one name per slot, replaced on equip. A sprinkler is here rather than "
                        + "absent because it is a real BssItem with a fixed slot; an enum constant "
                        + "with no item behind it is the lie EquipmentSlot's own header warns about");
    }

    @Test
    void anArmourIsNotTheToolsSlot() {
        // The other half of the same invariant, stated from the armour's side, because armour's
        // slot is DATA and a data slot can name a slot it does not belong in. It cannot name a
        // slot that does not exist (Jackson refuses an unknown constant), and it cannot name the
        // tool slot (BssArmorConfig.getDefinitions() throws by name at registration) - and the
        // second is asserted by BssArmorDefinitionTest, where the throwing lives.
        //
        // AMULET joins TOOL in the set of constants BssArmorConfig rejects, and the reason it is
        // named here rather than left to the set assertion above is that it is the one a reader is
        // most likely to reach for: an amulet is not armour, and its slot is not an armour slot.
        BssArmor helmet = new BssArmor();
        helmet.setName("helmet");
        helmet.setSlot(EquipmentSlot.HAT);

        assertEquals(EquipmentSlot.HAT, helmet.getSlot());
        assertNotEquals(EquipmentSlot.TOOL, helmet.getSlot());
        assertNotEquals(EquipmentSlot.AMULET, helmet.getSlot());
        assertTrue(EquipmentSlot.HAT.isArmor());
    }

    /** The one sanctioned way into a Beeswarm inventory. */
    private static void give(BeeSwarmPlayer player, BssTool tool) {
        boolean added = new BeeSwarmPlayerService(null, null).addItem(player, tool);
        assertTrue(added, "the test's own fixture could not place " + tool.getName()
                + " - the inventory limit is lower than the test expects");
    }

}
