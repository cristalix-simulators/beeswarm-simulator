package dev.matswuuu.simulator.beeswarm.passive;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.modifier.AttachedItemModifiers;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.PlayerPositions;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * A player wearing modifiers, standing on a flower. The one setup both passive test classes need.
 *
 * <p>Public for {@link PollenFixtures}'s reason and by its precedent: the walking sweep pays through
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}, so asserting its payout against a
 * stubbed funnel would assert nothing about the funnel, and every stat that funnel reads has to be
 * registered as the right <em>class</em> — which is what {@link PollenFixtures#player()} exists for. A
 * copy of those recipes here would be the duplication this repository has refused nine times.
 *
 * <h2>The centre block is named, not indexed</h2>
 *
 * <p>{@link PollenFixtures#fieldService(int, FieldColor)} builds a {@code FieldArea} of radius 1 and
 * height 0, and {@link dev.matswuuu.simulator.beeswarm.field.FieldArea#positions()} expands that to
 * <b>five</b> blocks — the centre plus its four orthogonal neighbours, because the filter is
 * {@code x*x + y*y + z*z <= radius*radius} over offsets and {@code (0,0,±1)} is inside a radius of 1.
 * So the centre is {@link #CENTRE} and every flower is resolved through
 * {@link FieldService#getFlowerBlock} rather than through a list index: an index would silently
 * point at {@code (-1, 64, 0)}, which is a real flower of the same field and would make every
 * assertion about the wrong one pass vacuously. That mistake was made and caught while writing
 * {@link WalkingPassiveServiceTest}, which is why {@link #CENTRE} exists rather than a
 * {@code get(0)}.
 *
 * <h2>The modifiers are hand-built, and that is the point</h2>
 *
 * <p>{@link #modifier} does not roll: {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService}
 * needs a {@code GameObjectService} and a {@code BeeSwarmPlayerService}, and the second needs a live
 * inventory with limits. The rules under test are the <em>count</em> rule and the <em>host</em> rule,
 * neither of which cares how a modifier got its id — and a hand-built one puts the id under the
 * test's control, which is what {@link #equip} has to assert against.
 */
public final class PassiveFixtures {

    /** The world {@link PollenFixtures}'s one field lives in. */
    public static final String WORLD = PollenFixtures.WORLD;

    /**
     * The centre block of {@link #fieldService()}'s field: {@code (0, 64, 0)} in {@link #WORLD}.
     *
     * <p>The block {@link #flower(FieldService)} returns and the block {@link #onTheFlower()} puts a
     * player on, and both are resolved from this one constant rather than from two assumptions about
     * a list order.
     */
    public static final FieldPosition CENTRE = new FieldPosition(WORLD, 0, 64, 0);

    /**
     * Where a player with any passive stands: on {@link #CENTRE}, at integral coordinates.
     *
     * <p>Integral on purpose. {@link #allAt} goes through
     * {@link PlayerPosition#toBlockPosition()}, which floors, and a player at {@code (0.9, 64.0, 0.0)}
     * would prove the flooring works — which is worth a test, and belongs in one rather than in the
     * shared recipe.
     */
    public static PlayerPosition onTheFlower() {
        return new PlayerPosition(WORLD, 0.0D, 64.0D, 0.0D);
    }

    /** Where a player stands when nothing covers them, so the sweep finds no flower. */
    public static final PlayerPosition ON_BARE_GROUND = new PlayerPosition(WORLD, 900.0D, 64.0D, 900.0D);

    private PassiveFixtures() {
    }

    /**
     * A player the collection funnel will pay: every stat it reads registered at the right class, one
     * bee so the one-bee field is open, and a honey balance so {@code setHoney} has somewhere to
     * write.
     *
     * <p>The bee is the half that is easy to forget and fatal without: {@code PollenManager} refuses a
     * collection from a field the player has not unlocked, logging a warning, so a player with an
     * empty roster would make every pollen assertion read zero for a reason that has nothing to do
     * with the passive.
     */
    public static BeeSwarmPlayer player() {
        BeeSwarmPlayer player = PollenFixtures.player();
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        return player;
    }

    /** The one-field {@link FieldService} every test here collects from. */
    public static FieldService fieldService() {
        return PollenFixtures.fieldService(1, FieldColor.RED);
    }

    /**
     * The flower at {@link #CENTRE}, resolved through the service's own map.
     *
     * <p>Not {@code getFlowers().get(0)}: the field's flower list is in {@code FieldArea}'s loop order,
     * which puts {@code (-1, 64, 0)} first, so index 0 is a real flower of the same field and every
     * assertion written against it would be about the wrong block.
     */
    public static FlowerBlock flower(FieldService fieldService) {
        FlowerBlock flower = fieldService.getFlowerBlock(CENTRE);
        if (flower == null) {
            throw new AssertionError("no flower at " + CENTRE + ". The fixture field is a radius-1 "
                    + "disc around (0, 64, 0) in " + WORLD + ", so this cannot happen unless "
                    + "FieldArea or PollenFixtures changed shape.");
        }
        return flower;
    }

    /**
     * A modifier carrying exactly {@code passives}, with a fresh identity and a name that resolves to
     * nothing in particular — the name is never consulted, the id is.
     */
    public static BssStatItemModifier modifier(PassiveAbility... passives) {
        BssStatItemModifier modifier = new BssStatItemModifier();
        modifier.setId(UUID.randomUUID());
        modifier.setName("test-modifier");
        modifier.setPassives(new LinkedHashSet<>(List.of(passives)));
        return modifier;
    }

    /**
     * Equips {@code itemName} in {@code slot} and sockets {@code count} modifiers into it, all
     * naming {@code ability}.
     *
     * <p>Everything here goes through the inventory's own public accessors rather than through
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService#attach}, for a reason
     * that is about what is under test: {@code attach} is a frozen, unreached production path whose
     * own correctness {@code BssStatItemModifierWiringTest} already asserts, and
     * {@code SimulatorPlayerInventory.addItem} is package-private in
     * {@code dev.matswuuu.simulator.player} while the only sanctioned route,
     * {@code SimulatorPlayerService.addItem}, needs a live inventory with limits.
     *
     * @return the modifiers placed, in slot order, so a test can assert against a specific one
     * @throws IllegalArgumentException above {@link AttachedItemModifiers#SLOTS}, because seven is the
     *                                  ceiling {@link PassiveAbilityGrants#PASSIVE_COUNT} is measured
     *                                  against and a fixture that could exceed it would assert about
     *                                  a state the game cannot produce
     */
    public static List<BssStatItemModifier> equip(BeeSwarmPlayer player,
                                                  EquipmentSlot slot,
                                                  String itemName,
                                                  int count,
                                                  PassiveAbility ability) {
        if (count > AttachedItemModifiers.SLOTS) {
            throw new IllegalArgumentException("Asked for " + count + " modifiers but there are only "
                    + AttachedItemModifiers.SLOTS + " slots, and seven is the ceiling "
                    + "PassiveAbilityGrants.PASSIVE_COUNT is measured against");
        }
        player.getInventory().getEquipment().put(slot, itemName);

        AttachedItemModifiers attached = new AttachedItemModifiers();
        attached.setItemName(itemName);
        List<BssStatItemModifier> placed = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            BssStatItemModifier modifier = modifier(ability);
            hold(player, modifier);
            attached.getSlots().put(i, modifier.getId());
            placed.add(modifier);
        }
        player.getInventory().getItemModifiers().put(slot, attached);
        return List.copyOf(placed);
    }

    /**
     * Puts a modifier into the player's inventory so {@code getItem(UUID)} resolves it.
     *
     * <p>Writing the live multimap rather than replacing it, because the player under test already has
     * an inventory with limits on it and {@code setItems} would hand it one with none — which is a
     * second thing being tested in a test about passives.
     */
    public static void hold(BeeSwarmPlayer player, BssStatItemModifier modifier) {
        Multimap<String, GameObject> items = player.getInventory().getItems();
        items.put(SimulatorPlayerInventory.OTHER, modifier);
    }

    /**
     * Takes a modifier back out of the inventory, as a trade or an admin deletion would.
     *
     * <p>Leaves the {@link AttachedItemModifiers} entry pointing at its id, which is exactly the state
     * a saved player can be in — and the state
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedModifierPassiveCounts}
     * has to degrade rather than throw on.
     */
    public static void release(BeeSwarmPlayer player, BssStatItemModifier modifier) {
        Multimap<String, GameObject> items = player.getInventory().getItems();
        items.remove(SimulatorPlayerInventory.OTHER, (GameObject) modifier);
    }

    /**
     * Swaps the item in {@code slot} without touching the modifiers attached to that slot.
     *
     * <p>The state a real player reaches by equipping a different hat over the old one, and the one
     * {@link AttachedItemModifiers#getItemName()} exists to make inert: the modifiers stay in the map
     * but stop contributing. Written directly rather than through a service because
     * {@link dev.matswuuu.simulator.beeswarm.item.BssEquipment#equip} needs a {@code GameObjectService}
     * and this has to be reachable without one.
     */
    public static void swapEquippedItem(BeeSwarmPlayer player, EquipmentSlot slot, String otherItem) {
        player.getInventory().getEquipment().put(slot, otherItem);
    }

    /**
     * Replaces the whole equipment multimap with an empty one, so a modifier is held by nobody.
     *
     * <p>{@code ArrayListMultimap} rather than the platform's default because the only requirement is
     * that {@code getItems} answers it and {@code getItem(UUID)} scans it; {@link #release} is the
     * narrower way to do this and this exists for the one case where the inventory should start empty.
     */
    public static void emptyInventory(BeeSwarmPlayer player) {
        player.getInventory().setItems(ArrayListMultimap.create());
    }

    /**
     * Who is online: the given players, in order, which is the composition root's enumeration seam.
     *
     * <p>Typed as the seam's own {@code Supplier<Collection<...>>} rather than the narrower
     * {@code Supplier<List<...>>} so the lambda is assignable without a cast at the call site — the
     * same reason the sweep's constructor takes the wide type, matching
     * {@code BssEffectService}'s and {@code SprinklerService}'s existing supplier parameters.
     */
    public static Supplier<Collection<BeeSwarmPlayer>> online(BeeSwarmPlayer... players) {
        List<BeeSwarmPlayer> copy = List.of(players);
        return () -> copy;
    }

    /** A position seam that puts every player in the same place. */
    public static PlayerPositions allAt(PlayerPosition position) {
        return playerId -> position;
    }

    /** A position seam that can place nobody, for the logged-out race. */
    public static PlayerPositions unplaceable() {
        return playerId -> null;
    }

}