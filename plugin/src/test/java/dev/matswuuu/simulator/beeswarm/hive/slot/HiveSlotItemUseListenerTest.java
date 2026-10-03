package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.game.GameObjectService;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The {@code bss:slot_item_use} dispatcher and the {@code bss:use-jelly} charge, over the real item
 * services and the shipped configs.
 *
 * <h2>Every case drives {@code onMessage}, not the method inside</h2>
 *
 * <p>Both listeners are entered through the platform's own {@code PayloadListener} entry point, with
 * the Bukkit player mocked to resolve to the fixture — the same seam the platform's
 * {@code UseItemHandler} uses. A test that reached past it into a package-private branch would prove
 * the branch and not the wiring, and the wiring is what this slice added.
 *
 * <h2>What is asserted here is the dispatch, and each case is a branch</h2>
 *
 * <p>{@link HiveSlotItemUseListener} replaced a Spring event bus with three branches, so the tests are
 * one per branch plus the guards in front of them. Every collaborator is the real service over
 * {@code BssTestConfigs}'s shipped configs — {@link HiveSlotFixtures} builds them — because a
 * dispatcher proven against mocks proves that it calls something.
 *
 * <h2>Two channels are pinned to their frozen strings</h2>
 *
 * <p>{@code bss:slot_item_use} is the only channel in {@code BssChannel} with underscores, which is
 * exactly the kind of constant that gets tidied by accident. These are the two classes that answer on
 * it and its sibling, so the strings are asserted here.
 */
class HiveSlotItemUseListenerTest {

    private static final UUID PLAYER_ID = new UUID(0xB33, 58L);

    private BeeSwarmPlayer player;
    private Player bukkit;
    private GameObjectService eggs;
    private GameObjectService treats;
    private GameObjectService jellies;
    private HiveSlotItemUseListener listener;
    private UseJellyListener jellyListener;
    private RecordingMenu menu;

    @BeforeAll
    static void registerTypes() {
        HiveSlotFixtures.registerTypes();
    }

    @BeforeEach
    void setUp() {
        this.player = HiveSlotFixtures.player(PLAYER_ID);
        this.eggs = HiveSlotFixtures.eggs();
        this.treats = HiveSlotFixtures.treats();
        this.jellies = HiveSlotFixtures.jellies();

        this.bukkit = mock(Player.class);
        when(this.bukkit.getBungeePlayer()).thenReturn(this.player);
        when(this.bukkit.getName()).thenReturn("slot-tester");

        // A real HiveSlotMenu with its send overridden, so the collaborators the listeners need are
        // non-null and the refresh step is still observable. A Mockito mock of the class would be the
        // same thing with more indirection.
        this.menu = new RecordingMenu();
        this.listener = new HiveSlotItemUseListener(HiveSlotFixtures.hatchService(),
                HiveSlotFixtures.treatFeedService(), this.menu);
        this.jellyListener = new UseJellyListener(
                HiveSlotFixtures.jellyTransformService(new HiveSlotFixtures.FixedRandom(0.5)),
                new BeeSwarmPlayerService(null, null), this.menu);
    }

    /** The monolith's own entry: put an item in a slot. */
    private void use(int beeIndex, String itemName, long amount) {
        this.listener.onMessage(this.bukkit, new HiveSlotItemUsePayload(beeIndex, itemName, amount));
    }

    /** The jelly modal's own entry. */
    private void useJelly(int beeIndex, String itemName, int amount) {
        this.jellyListener.onMessage(this.bukkit,
                new UseJellyPayload(beeIndex, itemName, amount, new JellyUsageSettings(null)));
    }

    // ------------------------------------------------------------------ the channels

    @Test
    @DisplayName("the item-use channel is the monolith's underscores and nothing renamed it")
    void theItemUseChannelIsTheFrozenString() {
        assertEquals("bss:slot_item_use", this.listener.getChannel());
        assertEquals(BssChannel.HIVE_SLOT_ITEM_USE, this.listener.getChannel(),
                "and it is read off the frozen constant rather than written out");
    }

    @Test
    @DisplayName("the jelly channel is the monolith's, and the two listeners share no channel")
    void theJellyChannelIsDistinctFromTheItemUseChannel() {
        assertEquals("bss:use-jelly", this.jellyListener.getChannel());
        assertFalse(this.listener.getChannel().equals(this.jellyListener.getChannel()),
                "a jelly is rerolled on its own channel and an egg is not; one channel for both would "
                        + "make the jelly's 'no listener on the slot channel' exclusion unobservable");
    }

    // ------------------------------------------------------------------ the egg branch

    @Test
    @DisplayName("an egg in an empty slot hatches a bee into the roster")
    void anEggInAnEmptySlotHatchesABee() {
        BssEgg egg = HiveSlotFixtures.give(this.player, this.eggs,
                HiveSlotFixtures.BEE_EGG, BssEgg.class);

        use(0, egg.getName(), 1L);

        assertEquals(1, this.player.getBees().size(),
                "the monolith's createBee appends when the index is one past the end, and this is the "
                        + "only producer of a roster entry in the whole platform");
        BeeSwarmPlayer.BeeEntry hatched = this.player.getBees().get(0);
        assertEquals(HiveSlotFixtures.BEE, hatched.getType(),
                "a CERTAIN egg resolves its species by name, so this is exact rather than a roll");
        assertEquals(0L, hatched.getBond(), "and a fresh bee starts at bond zero, which is level 1");
    }

    @Test
    @DisplayName("an egg over an occupied slot replaces that bee and does not carry its bond")
    void anEggOverAnOccupiedSlotReplaces() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 3, 500L));
        BssEgg egg = HiveSlotFixtures.give(this.player, this.eggs,
                HiveSlotFixtures.BEE_EGG, BssEgg.class);

        use(0, egg.getName(), 1L);

        assertEquals(1, this.player.getBees().size(), "a replace, not an append");
        assertEquals(0L, this.player.getBees().get(0).getBond(),
                "a HATCH starts the new bee at zero. Carrying the bond across is the jelly's "
                        + "transform, not the egg's hatch - BssEggHatchService keeps the two apart and "
                        + "this is the branch that would notice if it did not");
    }

    @Test
    @DisplayName("the payload's bee index is the roster index the hatch writes")
    void thePayloadsBeeIndexIsTheIndexTheHatchWrites() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 0L));
        this.player.getBees().add(null);
        BssEgg egg = HiveSlotFixtures.give(this.player, this.eggs,
                HiveSlotFixtures.BEE_EGG, BssEgg.class);

        use(1, egg.getName(), 1L);

        assertEquals(2, this.player.getBees().size(),
                "an empty slot is a null roster entry, which the bee chain itself models - see "
                        + "ServerBeeEntityController, which keeps a null rather than dropping it so "
                        + "that every later bee's slot index survives");
        assertNotNull(this.player.getBees().get(1),
                "and hatching into it filled that index, not index 0");
    }

    // ------------------------------------------------------------------ the treat branch

    @Test
    @DisplayName("a treat raises the bee's bond, and writes the level with it")
    void aTreatRaisesTheBeesBond() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 0L));
        BssTreat treat = HiveSlotFixtures.give(this.player, this.treats, "star-treat", BssTreat.class);
        HiveSlotFixtures.stack(treat, 3L);

        use(0, treat.getName(), 3L);

        BeeSwarmPlayer.BeeEntry fed = this.player.getBees().get(0);
        assertTrue(fed.getBond() > 0L,
                "star-treat ships 1000 bond, so three are 3000 before BOND_TREATS, which is 1.0 at the "
                        + "shipped default. This is the writer for BeeEntry.bond - without it every bee "
                        + "on this platform is level 1 forever, and level is what BeeUtil.getSpeed "
                        + "turns into a step size");
        assertEquals(BeeUtil.getBeeLevel(fed.getBond()), fed.getLevel(),
                "the level is a DERIVED snapshot and both are persisted, so a writer that moved one "
                        + "and not the other would desynchronise them");
    }

    @Test
    @DisplayName("asking for more treats than the bag holds is refused, which is the monolith's guard")
    void askingForMoreTreatsThanTheBagHoldsIsRefused() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 0L));
        BssTreat treat = HiveSlotFixtures.give(this.player, this.treats, "star-treat", BssTreat.class);
        HiveSlotFixtures.stack(treat, 2L);

        use(0, treat.getName(), 3L);

        assertEquals(0L, this.player.getBees().get(0).getBond(),
                "`if (item.getAmount() < amount)` logged \"Probably cheater\" and returned, and that "
                        + "is the one guard the monolith put in front of its own event");
        assertEquals(List.of(), this.menu.opened, "and a refused use redraws nothing");
    }

    // ------------------------------------------------------------------ the jelly refusal

    @Test
    @DisplayName("a jelly on the item-use channel does nothing, which is the monolith's behaviour")
    void aJellyOnTheItemUseChannelDoesNothing() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 77L));
        BssJelly jelly = HiveSlotFixtures.give(this.player, this.jellies, "royal-jelly", BssJelly.class);
        HiveSlotFixtures.stack(jelly, 4L);

        use(0, jelly.getName(), 1L);

        assertEquals(1, this.player.getBees().size(), "no reroll: the roster is unchanged");
        assertEquals(77L, this.player.getBees().get(0).getBond(),
                "and the bee is untouched. The monolith's UserUseSlotItemEvent had three listeners "
                        + "and none was for Jelly, so this is exactly what a jelly did there");
        assertEquals(4L, jelly.getQuantity().toLong(), "and the jelly is not spent either");
    }

    @Test
    @DisplayName("an item no slot accepts is refused by name, not silently ignored")
    void anItemNoSlotAcceptsIsRefused() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 0L));
        var tool = HiveSlotFixtures.tools().create("scooper");

        use(0, tool.getName(), 1L);

        assertEquals(List.of(), this.menu.opened, "nothing happened");
        assertEquals(0L, this.player.getBees().get(0).getBond(),
                "and the bee is untouched. Unreachable through the client, which only offers eggs, "
                        + "jellies and treats - the branch exists so an item family that grows a "
                        + "hive-slot use has to meet it");
    }

    // ------------------------------------------------------------------ the jelly channel

    @Test
    @DisplayName("a jelly refuses an EVENT bee, changes nothing and charges nothing")
    void aJellyRefusesAnEventBee() {
        // `bear` is one of the five EVENT species in configs/bee.yml. Both shipped jellies declare
        // availableRarities COMMON..MYTHIC, so an EVENT bee is outside both - and the gate is on the
        // rarity the bee ALREADY IS, because the transform replaces it in place and a certain-egg-only
        // species is not something a reroll may destroy. That is the monolith's own first two lines.
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry("bear", 1, 900L));
        BssJelly jelly = HiveSlotFixtures.give(this.player, this.jellies, "royal-jelly", BssJelly.class);
        HiveSlotFixtures.stack(jelly, 4L);

        useJelly(0, jelly.getName(), 4);

        assertEquals("bear", this.player.getBees().get(0).getType(),
                "the species is unchanged - the availableRarities gate refused before any roll");
        assertEquals(900L, this.player.getBees().get(0).getBond(),
                "and the bond is unchanged: a refused transform must leave the bee exactly as it was");
        assertEquals(4L, jelly.getQuantity().toLong(),
                "and it charges nothing: BssJellyTransformService answers 0 and charge() returns early "
                        + "on a non-positive amount");
    }

    @Test
    @DisplayName("a jelly charges only what the reroll used, and a partial charge is a subtraction")
    void aJellyChargesOnlyWhatItUsed() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 900L));
        BssJelly jelly = HiveSlotFixtures.give(this.player, this.jellies, "star-jelly", BssJelly.class);
        HiveSlotFixtures.stack(jelly, 9L);

        useJelly(0, jelly.getName(), 9);

        // Read through the inventory, not off the local reference: a whole-stack charge removes the
        // entry, and a detached object would still report its old quantity and hide that.
        long left = this.player.getInventory().getItem(jelly.getName())
                .map(BssJelly.class::cast).map(j -> j.getQuantity().toLong()).orElse(-1L);
        assertEquals(8L, left,
                "star-jelly prices RARE at one jelly (chance 1), and the transform is satisfied by the "
                        + "guaranteed rung, so it spent 1 of a budget of 9. This is the assertion that "
                        + "pins the direction of UseItemHandler.takeItem's comparison: charged against "
                        + "the stack, a partial spend subtracts - read the other way round, 9 >= 1 takes "
                        + "the whole stack and this would be -1");
        assertEquals("bomber", this.player.getBees().get(0).getType(),
                "and the bee was rerolled into a RARE species, so the charge bought something");
        assertEquals(900L, this.player.getBees().get(0).getBond(),
                "carrying the bond across, which is what distinguishes a jelly reroll from a reset");
    }

    @Test
    @DisplayName("a jelly that empties the stack removes the entry rather than leaving a zero")
    void aJellyThatEmptiesTheStackRemovesTheEntry() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 900L));
        BssJelly jelly = HiveSlotFixtures.give(this.player, this.jellies, "star-jelly", BssJelly.class);
        HiveSlotFixtures.stack(jelly, 1L);

        useJelly(0, jelly.getName(), 1);

        assertTrue(this.player.getInventory().getItem(jelly.getName()).isEmpty(),
                "SimulatorPlayerInventory.removeItem is a Multimap.remove, so a whole-stack charge "
                        + "takes the entry out rather than leaving a zero-quantity jelly the client's "
                        + "catalogue would still draw");
    }

    @Test
    @DisplayName("a jelly on an empty slot is refused, which is the monolith's null-bee guard")
    void aJellyOnAnEmptySlotIsRefused() {
        BssJelly jelly = HiveSlotFixtures.give(this.player, this.jellies, "star-jelly", BssJelly.class);
        HiveSlotFixtures.stack(jelly, 3L);

        useJelly(0, jelly.getName(), 3);

        assertTrue(this.player.getBees().isEmpty(), "no roster entry was made");
        assertEquals(3L, jelly.getQuantity().toLong(),
                "and nothing was spent. The monolith's guard was a null-bee read; the bounds check "
                        + "here also covers an index past the end, which would have thrown on "
                        + "getBees().get(beeIndex)");
    }

    // ------------------------------------------------------------------ the non-consumption

    @Test
    @DisplayName("an egg used in a slot is NOT consumed, which is the monolith's own behaviour")
    void anEggUsedInASlotIsNotConsumed() {
        BssEgg egg = HiveSlotFixtures.give(this.player, this.eggs,
                HiveSlotFixtures.BEE_EGG, BssEgg.class);

        use(0, egg.getName(), 1L);

        assertEquals(1, this.player.getBees().size(), "the egg WAS used - a bee exists");
        assertTrue(this.player.getInventory().getItem(egg.getName()).isPresent(),
                "and the egg is still in the bag. The monolith's slot-item-use listener fired "
                        + "UserUseSlotItemEvent with amount = -amount and no listener ever wrote that "
                        + "back, so an egg fed through a slot was used and not spent. Reproduced "
                        + "rather than fixed: consuming it changes the economy, and the fix is one "
                        + "call - HiveSlotItemUseListener.charge - in the egg branch");
    }

    @Test
    @DisplayName("a treat used in a slot is not consumed either, and for the same reason")
    void aTreatUsedInASlotIsNotConsumed() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 0L));
        BssTreat treat = HiveSlotFixtures.give(this.player, this.treats, "star-treat", BssTreat.class);
        HiveSlotFixtures.stack(treat, 5L);

        use(0, treat.getName(), 5L);

        assertTrue(this.player.getBees().get(0).getBond() > 0L, "the treat was fed");
        assertEquals(5L, treat.getQuantity().toLong(),
                "and all five are still in the bag - BeeService.feed did not consume them either, so "
                        + "both halves of the monolith's own path leave the stack alone. The jelly "
                        + "channel is the one that spends, and it is tested above");
    }

    // ------------------------------------------------------------------ the dispatch surface

    @Test
    @DisplayName("both channels end at the menu refresh, because the monolith's did")
    void bothChannelsEndAtTheMenuRefresh() {
        this.player.getBees().add(new BeeSwarmPlayer.BeeEntry(HiveSlotFixtures.BEE, 1, 0L));
        BssTreat treat = HiveSlotFixtures.give(this.player, this.treats, "star-treat", BssTreat.class);

        use(0, treat.getName(), 1L);
        assertEquals(List.of(0), this.menu.opened,
                "the client's slot view is redrawn from what the use did, and without it a client "
                        + "that fed a treat would still draw the bond it had before");

        HiveSlotFixtures.give(this.player, this.jellies, "star-jelly", BssJelly.class);
        useJelly(0, "star-jelly", 1);
        assertEquals(List.of(0, 0), this.menu.opened, "and the jelly path redraws it too");
    }

    @Test
    @DisplayName("a payload for a player who is not a Beeswarm player is refused")
    void aPayloadForANonBeeswarmPlayerIsRefused() {
        when(this.bukkit.getBungeePlayer()).thenReturn(mock(dev.matswuuu.simulator.player.SimulatorPlayer.class));

        use(0, HiveSlotFixtures.BEE_EGG, 1L);

        assertEquals(List.of(), this.menu.opened,
                "the logged-out race ServerBeeHiveHandler.makeHoney already drops rather than throws "
                        + "on. A ClassCastException here would be a per-press crash");
    }

    /**
     * A {@link HiveSlotMenu} that records the refresh instead of sending it.
     *
     * <p>A subclass rather than a Mockito mock: the class is a collaborator with one method, and this
     * keeps the real constructor's collaborators in play so a null there still fails the fixture.
     */
    private static final class RecordingMenu extends HiveSlotMenu {

        private final List<Integer> opened = new ArrayList<>();

        private RecordingMenu() {
            super(mock(dev.matswuuu.message.MessageService.class), HiveSlotFixtures.beeTypes());
        }

        @Override
        public void open(BeeSwarmPlayer player, int beeIndex) {
            this.opened.add(beeIndex);
        }

    }

}
