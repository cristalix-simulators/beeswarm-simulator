package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.item.BssItem;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.modifier.AttachedItemModifiers;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.stat.Stat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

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
     * Which modifiers are socketed into which equipped item, by modifier slot index.
     * Persisted by {@code BeeSwarmPlayerDocument}, beside {@link #equipment} and for the same reason:
     * {@code PlayerInventoryDocument} persists the item multimap and nothing else.
     *
     * <p>The monolith's {@code EquipableItem.modifiers} was a field on the item; this is the same
     * information in the only place this platform can hold it, because a tool's and a mask's
     * documents store a name alone and a {@code BssTool} has no runtime state to add one to. The
     * key is the <b>slot</b> and the value carries the <b>item name</b> the modifiers belong to — see
     * {@link AttachedItemModifiers} for why that second half is load-bearing rather than redundant.
     *
     * <p>Declared {@code Map}, filled {@link EnumMap}, for {@link #equipment}'s reason: Jackson builds
     * the setter's argument from the declared type and would otherwise be asked to construct an
     * {@code EnumMap} reflectively for keys it has not seen. The nested {@code Map<Integer, UUID>}
     * inside each value is a {@code LinkedHashMap} from {@link AttachedItemModifiers}' own field
     * initialiser, which the same setter hands over.
     */
    private Map<EquipmentSlot, AttachedItemModifiers> itemModifiers = new EnumMap<>(EquipmentSlot.class);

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
     * {@code Stat.canMerge} compares the stat's own name. The same argument is why modifiers needed
     * no second provider either — see {@link #getEquippedModifierStats()}.
     *
     * <p>The returned {@link Stat}s are the live ones on the items, not copies, and
     * {@code SimulatorPlayer.getStatValue} only reads them — the same contract its own aura and pet
     * providers rely on.
     */
    public Collection<Stat> getEquippedStats() {
        List<Stat> stats = new ArrayList<>();
        for (EquipmentSlot slot : equipment.keySet()) {
            getEquipped(slot).ifPresent(item -> stats.addAll(item.getStats()));
        }
        // The modifiers of the item in each slot, and not of the slot: a modifier's whole behaviour is
        // that it grants only while its host is worn, which is what the monolith's
        // EquipableItem.getStats() did by merging modifiers.values() into the item's own buffs. On
        // this platform the modifiers are not on the item, so the link has to be made here — and it is
        // made here rather than in a second StatProvider because SimulatorPlayer has no
        // unregisterStatProvider and a provider per attach would accumulate for the life of the
        // player. See BeeSwarmPlayer's constructor for the whole argument.
        stats.addAll(getEquippedModifierStats());
        return stats;
    }

    /**
     * The modifiers socketed into the item currently in each slot, and their stats.
     *
     * <p>The second term of {@link #getEquippedStats()}'s sum, and the monolith's
     * {@code EquipableItem.getStats()} modifier half written out: for every modifier slot of every
     * equipped item, that modifier's effective (level-scaled) stats.
     *
     * <p><b>An entry contributes only while its {@link AttachedItemModifiers#getItemName()} is the
     * name in that slot.</b> That is the guard {@link AttachedItemModifiers} exists for: the map is
     * keyed by slot and a slot can change items, so without it a hat swapped for a net would bring
     * the hat's modifiers with it.
     *
     * <p>A modifier the player no longer holds — consumed, traded, or removed by an admin — resolves
     * to nothing and contributes nothing, because {@link #getItem(UUID)} is the only lookup here and
     * it answers empty for an absent id. Degrading to "grants less" rather than to a thrown exception
     * on a stat read is the same choice {@link #getEquipped(EquipmentSlot)} made for a name that no
     * longer resolves.
     */
    public Collection<Stat> getEquippedModifierStats() {
        List<Stat> stats = new ArrayList<>();
        for (Map.Entry<EquipmentSlot, AttachedItemModifiers> entry : itemModifiers.entrySet()) {
            AttachedItemModifiers attached = entry.getValue();
            if (attached == null || !Objects.equals(attached.getItemName(),
                    equipment.get(entry.getKey()))) {
                continue;
            }
            for (UUID modifierId : attached.getSlots().values()) {
                getItem(modifierId)
                        .filter(BssStatItemModifier.class::isInstance)
                        .map(BssStatItemModifier.class::cast)
                        .ifPresent(modifier -> stats.addAll(modifier.getStats()));
            }
        }
        return stats;
    }

    /**
     * How many of the modifiers on the item in {@code slot} name each passive ability: the monolith's
     * {@code EquipableItem.getAllPassiveAbilities()}, one equipped item at a time.
     *
     * <p><b>This is the reader {@link BssStatItemModifier#getPassives()} had never had.</b> Until this
     * method the modifier's passive list was read by exactly one thing —
     * {@link BssStatItemModifier#getExtraDescription()}, which renders it into a tooltip string — so a
     * modifier granting {@code FROST_WALK} displayed the word and granted nothing. It is the non-stat
     * twin of {@link #getEquippedModifierStats()}: same walk, same
     * {@link AttachedItemModifiers#getItemName()} guard, same degradation for a modifier the player no
     * longer holds, and a different question answered.
     *
     * <h2>Per slot, and not per player</h2>
     *
     * <p>The monolith counted across <em>one item's</em> modifiers and then thresholded that count,
     * so six modifiers naming the same passive had to be on the same hat. This method is per slot for
     * that reason and the threshold lives in
     * {@link dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants#PASSIVE_COUNT}, which walks
     * the slots. Aggregating first would grant passives the monolith never did, and a weaker rule that
     * reads as stronger is the shape of defect this port keeps being bitten by.
     *
     * <h2>Why an {@link EnumMap} and not whatever the modifiers happen to say</h2>
     *
     * <p>Keyed by {@link PassiveAbility}, so a count is only ever made for a constant that exists.
     * {@link BssStatItemModifier#getPassives()} is a {@code Set} of constants rather than the
     * {@code List<String>} it was while no enum existed, so a modifier whose document predates this
     * field and therefore carries an unrecognised name fails to bind at
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.persistent.BssStatItemModifierDocument}
     * rather than silently granting nothing — which is the whole point of the retype and the reason
     * {@code BssStatItemModifier}'s own javadoc assigned it to the passive wave.
     *
     * <p>Empty for a slot holding no item, for a slot no longer holding the modifiers' host, and for a
     * slot with no modifiers attached — all three of which mean "this item grants no passives", which
     * is the same answer {@link #getEquippedModifierStats()} gives for all three.
     */
    public Map<PassiveAbility, Integer> getEquippedModifierPassiveCounts(EquipmentSlot slot) {
        Map<PassiveAbility, Integer> counts = new EnumMap<>(PassiveAbility.class);
        AttachedItemModifiers attached = itemModifiers.get(slot);
        if (attached == null || !Objects.equals(attached.getItemName(), equipment.get(slot))) {
            return counts;
        }
        for (UUID modifierId : attached.getSlots().values()) {
            getItem(modifierId)
                    .filter(BssStatItemModifier.class::isInstance)
                    .map(BssStatItemModifier.class::cast)
                    .ifPresent(modifier -> {
                        for (PassiveAbility ability : modifier.getPassives()) {
                            counts.merge(ability, 1, Integer::sum);
                        }
                    });
        }
        return counts;
    }

}
