package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;

import java.util.Optional;

/**
 * Equipping and unequipping — the operations the platform has no name for.
 *
 * <p>The platform models <em>owning</em> an item and nothing else. {@code SimulatorPlayerInventory}
 * has sections, limits and a {@code Multimap<String, GameObject>}; there is no "worn in that slot"
 * anywhere in simulator-core or in {@code alien-simulator}. So this is the half of the concept
 * that is an operation, and {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory}
 * holds the half that is data.
 *
 * <p>Typed to {@link BssItem} rather than to one subtype, so a tool and a piece of armour go
 * through the same operation: the slot comes from the item in both cases and the equipment map
 * holds names in both cases, so there was never anything tool-specific about
 * {@link #equip(BeeSwarmPlayer, String)} but its return type. What the equipment map's key type
 * really says is "one item per slot", and that is {@code BssEquipment}'s invariant to keep.
 *
 * <h2>The StatProvider is registered by the player, not here</h2>
 *
 * <p>An equipped item's buffs reach {@code getStatValue} through
 * {@code SimulatorPlayer.registerStatProvider}, and the natural-looking thing to do — register a
 * provider on every equip — is wrong. {@code SimulatorPlayer} keeps its providers in a
 * {@code Set<StatProvider>} and offers <b>no</b> {@code unregisterStatProvider}, so a provider per
 * equip would accumulate one per equip for the life of the player: a small leak, and a set that
 * grows without bound. So the provider is registered <b>once</b>, in {@code BeeSwarmPlayer}'s
 * constructor, reading
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedStats()} lazily
 * on every call — and armour flows through that same single provider, not a second one, because
 * {@code getEquippedStats} walks the <em>slots</em> and does not know or care what kind of item
 * is in each. What this class has to do instead is invalidate the player's stat cache on every
 * change — {@link #equip} and {@link #unequip} both do — because {@code getStatValue} caches its
 * composed value and would otherwise keep serving the pre-equip number until something else
 * happened to miss. A hat and a net in the same player are therefore two entries in the map and
 * two more terms in one provider's sum, and nothing here had to change to make that true.
 *
 * <h2>Equipping does not grant the item</h2>
 *
 * <p>{@link #equip} equips an item the player <b>already owns</b> and answers empty if they do
 * not, which is the monolith's {@code EquipmentService.equipItem(user, itemId)}: it looked the item
 * up in {@code user.getItems()} and equipped whatever it found. Granting is a separate concern —
 * a shop purchase, an admin command, a kit — and those are later slices.
 *
 * <p><b>{@code SimulatorPlayerInventory.addItem} is package-private</b> in
 * {@code dev.matswuuu.simulator.player}, and {@code BeeSwarmPlayerInventory} is in
 * {@code dev.matswuuu.simulator.beeswarm.player}, so it cannot call it. The only sanctioned path is
 * {@code SimulatorPlayerService.addItem}/{@code takeItem}, which is what every game module uses
 * (19 call sites across alien, new-year and core). Anything that hands a player a tool or a hat
 * must go through that and not through {@code getItems(section).add(...)}, which bypasses the
 * per-item limit and the {@code CountableItem} stacking merge.
 */
public class BssEquipment {

    private final GameObjectService gameObjectService;

    public BssEquipment(GameObjectService gameObjectService) {
        this.gameObjectService = gameObjectService;
    }

    /**
     * Equips the owned item called {@code itemName} into its own slot, replacing whatever was
     * there.
     *
     * <p>The slot comes from the item ({@link BssTool#getSlot()} or {@link BssArmor#getSlot()}),
     * not from a parameter, because each item has exactly one and taking it as an argument would
     * invite {@code equip(TOOL, helmet)}.
     *
     * <p>A {@code BssArmor} whose slot is {@code null} is refused rather than written through.
     * It is reachable: {@code BssArmorDocument} restores the slot, but a document written before
     * this slice's fields existed has none, and a hand-built piece has none either. The
     * alternative is an {@code EnumMap.put(null, name)}, which answers {@code null} on the next
     * read and grants nothing — an equipped-looking slot that is silently empty.
     *
     * <p>Normalises before equipping. A piece bought from the shop after login has never been
     * through {@code initializeData}'s inventory sweep, so without this it would enter the slot
     * with an empty stat list and grant nothing until the player's next join — an item that looks
     * equipped and does nothing.
     *
     * @return the item now in the slot, or empty if the player does not own one by that name, or
     *         if it is an armour piece with no slot
     */
    public Optional<BssItem> equip(BeeSwarmPlayer player, String itemName) {
        Optional<BssItem> owned = ownedEquipable(player, itemName)
                .filter(item -> item.getSlot() != null);
        owned.ifPresent(gameObjectService::normalize);
        owned.ifPresent(item -> player.getInventory().getEquipment()
                .put(item.getSlot(), item.getName()));
        // After the put, so the cache cannot be repopulated between the two.
        owned.ifPresent(item -> player.invalidateStatCache());
        return owned;
    }

    /**
     * Clears {@code slot} and returns what was in it. The item stays in the inventory —
     * unequipping is not discarding, and the monolith's {@code StativeUnequippedEvent} path did
     * not touch {@code user.getItems()} either.
     *
     * @return the item that was equipped, or empty if the slot was already empty
     */
    public Optional<BssItem> unequip(BeeSwarmPlayer player, EquipmentSlot slot) {
        Optional<BssItem> removed = player.getInventory().getEquipped(slot);
        removed.ifPresent(item -> player.getInventory().getEquipment().remove(slot));
        removed.ifPresent(item -> player.invalidateStatCache());
        return removed;
    }

    /**
     * The player's item by that name, if they own one.
     *
     * <p>Both subtypes are accepted rather than a {@code BssTool} only, because the equipment map
     * holds both and the slot decides which is meaningful. The {@code instanceof} guard is not
     * paranoia about a name clash: {@code GameObjectService} keys every registered definition by
     * name across all {@code GameObjectConfig}s and throws on a duplicate, so a name can only be
     * one type. It is here because a name from a payload, a command or a config is untrusted
     * input and a bare cast on it is a way to hand a caller a {@link ClassCastException} from
     * three frames away.
     */
    private static Optional<BssItem> ownedEquipable(BeeSwarmPlayer player, String itemName) {
        if (itemName == null) {
            return Optional.empty();
        }
        Optional<? extends GameObject> found = player.getInventory().getItem(itemName);
        return found.filter(BssItem.class::isInstance).map(BssItem.class::cast);
    }

}
