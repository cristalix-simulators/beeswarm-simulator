package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.item.BssItem;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.stat.Stat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Beeswarm's inventory. It exists because {@code SimulatorPlayerInventory} is abstract and
 * {@code SimulatorPlayer}'s constructor calls the abstract {@code createInventory()} before any
 * subclass field is assigned, so the answer cannot depend on one.
 *
 * <p>The platform already defines what an inventory <em>is</em> — sections, per-item limits and a
 * multimap of {@code GameObject}s, all persisted by {@code PlayerInventoryDocument}. What it does
 * not define is <b>equipping</b>: nothing in simulator-core or {@code alien-simulator} says "this
 * item is worn in that slot", and {@code User.getEquipment()}'s
 * {@code Map<EquipmentKey, String>} has no counterpart at all. So the map lives here, which is
 * what this class's own comment claimed the slot was reserved for.
 *
 * <p>Beeswarm stores bees in {@link BeeSwarmPlayer#getBees()} instead, not here, because a bee is
 * a persistent value with a level and a bond rather than a stack of identical items.
 *
 * <h2>Slot to item <em>name</em>, not to item</h2>
 *
 * <p>The map is {@code EquipmentSlot -> String}, the monolith's exact shape, and for the same
 * reason: the item already lives in the inventory, so a reference here would be a second path to
 * one object and a second thing to keep consistent. It also means the equipment survives a tool
 * being removed from the config as an inert name rather than as a dangling instance.
 *
 * <h2>Declared as {@code Map}, filled as {@code EnumMap}</h2>
 *
 * <p>The field is typed {@code Map} and initialised to an {@link EnumMap} because Jackson builds
 * the setter's argument from the declared type, and a field declared {@code EnumMap} asks Jackson
 * to construct one reflectively for a map whose keys it has not seen yet. {@link #setEquipment}
 * is therefore only ever called by {@code BeeSwarmPlayerDocument.read()}, immediately after
 * {@code createInventory()}, and it hands over an {@code EnumMap} so the runtime type is the
 * intended one from the first use. Everything else — {@code equip}, {@code unequip} — goes
 * through {@link #getEquipment()} and mutates it, never through the setter, so no caller can be
 * left holding a replaced map.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BeeSwarmPlayerInventory extends SimulatorPlayerInventory {

    /** Which item is worn in which slot. Persisted by {@code BeeSwarmPlayerDocument}. */
    private Map<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);

    /**
     * The item in {@code slot}, resolved against the live inventory — so it is the same instance
     * the rest of the inventory sees, already normalised by
     * {@code SimulatorPlayerInitializer.initializeData} or by
     * {@link dev.matswuuu.simulator.beeswarm.item.BssEquipment#equip}.
     *
     * <p>Empty for an empty slot, and empty for a slot naming something the player no longer has:
     * the map holds a name, and if the item was consumed or the config entry removed the name
     * resolves to nothing. That is the honest answer and it degrades to "the slot grants nothing"
     * rather than to a thrown exception on a stat read.
     *
     * <p>Typed to the {@link dev.matswuuu.simulator.beeswarm.item.BssItem} base rather than to
     * one subtype, because a slot holds a tool or a piece of armour and the method cannot say
     * which without asking the item's own {@code slot} field. Every caller wants exactly that:
     * {@link #getEquippedStats()} reads buffs, which is the base class's own
     * {@code HasStats} contract, and {@link dev.matswuuu.simulator.beeswarm.item.BssEquipment}
     * unequips whatever it finds.
     */
    public Optional<BssItem> getEquipped(EquipmentSlot slot) {
        String name = equipment.get(slot);
        if (name == null) {
            return Optional.empty();
        }
        // A name resolves to one type: GameObjectService keys every registered definition by name
        // across all GameObjectConfigs and throws on a duplicate, so two items cannot share one.
        return getItem(name).map(BssItem.class::cast);
    }

    /**
     * Every equipped item's stats, flattened. This is the body of the player's single
     * {@code StatProvider} (registered in {@code BeeSwarmPlayer}'s constructor), and it is read
     * lazily on every {@code getStatValue} cache miss.
     *
     * <p>It walks the <em>slots</em> and not the inventory, so a tool or a hat the player owns
     * but has not equipped grants nothing. That is the whole point of the map: the monolith
     * applied an equipped item's buffs through {@code StativeEquippedEvent} and re-applied them on
     * {@code StativeUnequippedEvent}, so an owned-but-unworn item contributed exactly zero.
     *
     * <p>It also does not know what kind of item each slot holds, which is why armour needed no
     * second provider: a net's {@code TOOL_SPEED} and a hat's {@code DEFENSE} are two more terms
     * in the same sum, and {@code SimulatorPlayer.getStatValue} merges them independently because
     * {@code Stat.canMerge} compares the stat's own name.
     *
     * <p>The returned {@link Stat}s are the live ones on the items, not copies, and
     * {@code SimulatorPlayer.getStatValue} only reads them — the same contract its own aura and pet
     * providers rely on.
     */
    public Collection<Stat> getEquippedStats() {
        return equipment.keySet().stream()
                .map(this::getEquipped)
                .flatMap(Optional::stream)
                .flatMap(item -> item.getStats().stream())
                .toList();
    }

}
