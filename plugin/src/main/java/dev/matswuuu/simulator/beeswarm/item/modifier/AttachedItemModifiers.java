package dev.matswuuu.simulator.beeswarm.item.modifier;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The modifiers socketed into one equipped item: the monolith's
 * {@code EquipableItem.modifiers : Map<Integer, ItemModifier>}, split into the two halves the platform
 * forces apart.
 *
 * <h2>Why this is a class and not a bare map</h2>
 *
 * <p>The monolith kept the map <em>on the item</em>, so its key space was unambiguous: the map
 * belonged to one {@code EquipableItem} and its entries were that item's modifiers by construction.
 * On this platform the map lives on
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory} keyed by
 * {@link dev.matswuuu.simulator.beeswarm.item.EquipmentSlot} — the slot, not the item — and a slot
 * can hold different items over time. Without {@link #itemName} an item swapped into an occupied slot
 * would inherit the previous item's modifiers, which is a behaviour the monolith did not have and
 * which grants stats for an item the player is no longer wearing.
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedModifierStats()}
 * therefore contributes an entry <b>only while {@link #itemName} is the name currently in that
 * slot</b>. So:
 *
 * <ul>
 *   <li>unequipping and re-equipping the <em>same</em> item brings its modifiers back, because they
 *       never left — which is what the monolith did, and is the behaviour a player swapping a hat for
 *       a moment and putting it back expects;</li>
 *   <li>equipping a <em>different</em> item into the slot leaves the old entry inert and unreachable
 *       through {@code getEquippedModifierStats}, and putting the old item back restores it.</li>
 * </ul>
 *
 * <p>That is strictly more state than the monolith needed and strictly less state than a slot-keyed
 * map would have got wrong, and it is the whole reason this is a class.
 *
 * <h2>Why the key is a {@link UUID} and not the modifier's name</h2>
 *
 * <p>Two rolls of {@code red-starshard-common} are two objects with two different rolled stat sets
 * and two different levels, and {@link BssStatItemModifier#getName()} is the same string for both —
 * deliberately, because {@code GameObjectService.normalize} resolves a definition by it. A
 * name-valued map would therefore be ambiguous the moment a player held two of one definition, and
 * silently so: the platform's {@code SimulatorPlayerInventory.getItem(String)} returns the first
 * match.
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getItem(UUID)} answers
 * exactly this question — it is {@code public} in the resolved jar, and it is what
 * {@code IdentifiableGameObject} exists for. This is the half of
 * {@link dev.matswuuu.simulator.beeswarm.item.BssAmulet}'s documented limitation that a <em>new</em>
 * map gets right: the amulet's slot is a persisted {@code Map<EquipmentSlot, String>} that cannot
 * carry an id without a data migration, so it is still ambiguous. Nothing here is persisted in an old
 * shape, so nothing here has to be migrated.
 *
 * <h2>Seven slots, because the monolith's menu drew seven</h2>
 *
 * <p>{@code ItemModificationSlotElement}'s constructor built seven — {@code getModifierSlot(0)} through
 * {@code getModifierSlot(6)}, with index 6 {@code setButtonColor(ORANGE_62)} and a
 * {@code BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_BUY_ADDITIONAL_SLOT} tooltip, i.e. the
 * donate-gated extra that {@code gamePlayer.getPurchasedDonateItems().contains("modifier-slot")}
 * unlocked. {@link #SLOTS} is that seven.
 *
 * <p><b>Nothing here enforces the donate gate</b>, and that is stated rather than hidden:
 * {@code modifier-slot} is a Wave 3 donate product this repository does not define, and a gate on a
 * capability nothing can purchase is a gate that is always closed. So the six ordinary slots and the
 * seventh are all available, which is the monolith's behaviour for a player who had bought it. The
 * wave that adds the product adds the check in one place — {@link #isSlotAllowed(int)}.
 *
 * <h2>The names here are persisted JSON keys</h2>
 *
 * <p>{@code BeeSwarmPlayerDocument.itemModifiers} is a
 * {@code Map<EquipmentSlot, AttachedItemModifiers>}, so {@code AttachedItemModifiers}'s own field
 * names are JSON keys in every stored player's document, and its {@code Map<Integer, UUID>} keys are
 * the integers the monolith's {@code SetItemModifierPayload.slot} carried.
 */
@Data
public class AttachedItemModifiers {

    /**
     * The monolith's seven {@code getModifierSlot(0..6)} buttons, index 6 being the donate-gated
     * extra. A slot index outside {@code 0 … SLOTS-1} is refused by
     * {@link dev.matswuuu.simulator.beeswarm.item.BssModifierService#attach}.
     */
    public static final int SLOTS = 7;

    /**
     * The equipped item these modifiers belong to, or {@code null} for an entry that has never been
     * attached to anything. Compared against the inventory's equipment map before the modifiers are
     * counted — see the class comment.
     *
     * <p>Nullable because {@code @Data} generates a public setter and a stored {@code {"itemName":
     * null}} makes Jackson call it with null rather than leave the key absent; the field initialiser
     * only covers an <em>absent</em> key. A null here is inert, never a crash.
     */
    private String itemName;

    /**
     * Modifier slot index → the attached modifier's {@link UUID}.
     *
     * <p>A {@code LinkedHashMap} so the indices are enumerated in the order they were filled, which is
     * the order a tooltip and a future menu want, and a {@code Map} rather than a {@code List} so a
     * sparse set of indices — the monolith's menu lets a player fill slot 3 first — needs no
     * placeholder entries.
     */
    private Map<Integer, UUID> slots = new LinkedHashMap<>();

    /**
     * Whether {@code slot} is one this project allows. {@code 0 … SLOTS-1}.
     *
     * <p>A separate method so the donate gate has exactly one place to go when
     * {@code modifier-slot} is ported; see the class comment for why it is not there yet.
     */
    public static boolean isSlotAllowed(int slot) {
        return slot >= 0 && slot < SLOTS;
    }

}