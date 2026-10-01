package dev.matswuuu.simulator.beeswarm.item.modifier;

import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObjectService;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Rolling, socketing, upgrading and trading stat modifiers: the monolith's
 * {@code dev.matswuuu.beeswarm.item.modifier.ItemModifierService}, minus the parts that were a
 * client menu.
 *
 * <p><b>Not a {@code GameServices} component.</b> Its readers in the monolith were five payload
 * listeners on {@code bss:set-item-modifier}, {@code bss:upgrade-item-modifier},
 * {@code bss:open-item-modification-menu}, {@code bss:change-modifiers} and
 * {@code PlayerFlexibleNpcInteractBlacksmithEventListener}, and this project builds no UI — the
 * {@code mod} module is a twelve-line entrypoint and sends nothing. So it is a statement with no
 * assignment in {@code BeeSwarmSimulatorModule.registerBeans()}, which is the same shape
 * {@code AbilityService} and {@code BssTreatFeedService} take and for the same reason: a
 * {@code GameServices} component nothing reads is the lie {@code GameServices} exists to prevent.
 * The crate that <em>can</em> reach it from a payload does so through
 * {@link dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxHandler}, which is a
 * {@link dev.matswuuu.simulator.game.UseItemHandler} on the platform's own channel and therefore
 * not a {@code bss:} one.
 *
 * <h2>What the monolith's service did that this does not</h2>
 *
 * <p>Two things, both named here rather than left as a gap:
 *
 * <ul>
 *   <li><b>It fired {@code StativeEquippedEvent}/{@code StativeUnequippedEvent} around every
 *       attach and detach.</b> Those were how the monolith told {@code StatService} to add and remove
 *       an equippable's buffs. This platform has no such event: buffs reach {@code getStatValue}
 *       through the single {@code StatProvider} {@code BeeSwarmPlayer}'s constructor registers,
 *       which reads {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedStats()}
 *       lazily. So the equivalent of both events is one call —
 *       {@link BeeSwarmPlayer#invalidateStatCache()} — and every mutator here makes it.</li>
 *   <li><b>It removed the modifier from the player's item map while it was socketed and put it back
 *       on detach.</b> That was how the monolith marked "attached" in a {@code Map<String, AbstractItem>}
 *       with no other place to record it: {@code items.remove(modifier.getName())}. Here the
 *       attachment is recorded in {@link AttachedItemModifiers}, so the inventory copy is redundant
 *       bookkeeping — and removing it would have meant a player who unequips an item <em>loses</em>
 *       its modifiers, where the monolith put them back on detach and this keeps them. So a modifier
 *       stays in the inventory and is inert until socketed.</li>
 * </ul>
 *
 * <h2>What the upgrade subsystem can and cannot do here, and why the refusal is loud</h2>
 *
 * <p>{@code ItemModifierService.upgradeModifier} opened with
 * {@code if (level >= maxLevel) return}, then checked honey, then checked every upgrade item, and
 * only then subtracted honey, subtracted the items and raised the level. The order is kept — every
 * check precedes every mutation — and that is why {@link #upgrade} answers {@code false} rather than
 * throwing: the caller is a menu, and "you cannot afford this" is an answer, not an exception.
 *
 * <p><b>The item half of that cost cannot be charged on this platform, and {@link #upgrade} therefore
 * refuses every shipped rarity rather than charging half the price.</b> The reason is a shape
 * difference in the platform's service, read out of the resolved jar with {@code javap}:
 * {@code SimulatorPlayerService.hasEnoughItems(SimulatorPlayer, Map<String, ? extends Number>)} calls
 * {@code requireResource(key)} — so that overload is a <b>currency</b> API, not an item one — and
 * {@code requireResource} throws {@code IllegalStateException} for a name no
 * {@code simulator.resource} declares. The monolith's {@code upgradeItems} names
 * {@code strawberry}, {@code gumdrops}, {@code royal-jelly}, {@code stinger}, {@code magic-bean},
 * {@code glitter} and {@code stardust}, which are {@code GameObject}s on this platform, and the only
 * amount-based item operations that exist — {@code SimulatorPlayerInventory.addItem} and
 * {@code removeItem} — are <b>package-private</b> in {@code dev.matswuuu.simulator.player}.
 *
 * <p>So the three ways to "spend three strawberries" are all closed: the {@code Map} overloads would
 * throw on an undeclared resource, {@code playerService.takeItem} removes a whole
 * {@code GameObject} rather than three of a stack, and the inventory's own API is not ours to call.
 * The choice between them was:
 *
 * <ul>
 *   <li><b>Charge the honey only</b> — which would have made an upgrade cost a twentieth of what the
 *       balance says and handed a player a level for free. That is the silent-defect class this
 *       project has been bitten by repeatedly, so it was rejected.</li>
 *   <li><b>Drop {@code upgradeItems} from the config</b> — which would have thrown away a balance
 *       table with real numbers in it and left no way to tell whether the port had decided anything
 *       about it.</li>
 *   <li><b>Refuse, and say why.</b> {@link #upgrade} returns {@code false} and logs one {@code error}
 *       naming the rarity, its items and the missing API. The table stays in
 *       {@code modifier.yml} where a balance reader can see it, and the wave that adds an
 *       amount-based item API deletes three lines.</li>
 * </ul>
 *
 * <p>The honey half <em>is</em> chargeable and the cap <em>is</em> meaningful, so both run on the
 * path a rarity with an empty item table takes — which is the monolith's own path for such a rarity
 * and is what this class's tests exercise through a rarity with an empty item table.
 *
 * <h2>{@code exchange} is NOT here, and that is a decision rather than an omission</h2>
 *
 * <p>The monolith's {@code ItemModifierService.exchangeModifiers} paid
 * {@code changeReward.get(rarity)}, and every one of the five entries is {@code stardust: N}. The
 * monolith had {@code dev.matswuuu.beeswarm.data.item.inventoriable.StardustItem} — its own
 * {@code TYPE_MAP} entry, a registered {@code GameObject} — and this project has not ported it, and
 * {@code stardust} is not a {@code simulator.resource} either. So the payout has nowhere to go: not
 * {@code playerService.addItems}, which is resources, and not {@code addItem(GameObject)}, which
 * needs a definition that does not exist.
 *
 * <p>A method whose only possible outcome is "pay nothing" is a component with no reader, so it is
 * not written. {@code configs/modifier.yml} carries the {@code changeReward} table anyway, for the
 * same reason it carries {@code upgradeItems}: it is balance data, and the stardust wave is where it
 * becomes spendable — exactly as {@code configs/amulet.yml} treats {@code stardustAmount}. The caller
 * that made the monolith's exchange reachable was
 * {@code beeswarm-mod-ui}'s {@code ModifierChangeMenu}, a client menu this project does not build.
 */
@Slf4j
public class BssModifierService {

    private final GameObjectService gameObjectService;
    private final BeeSwarmPlayerService playerService;

    /**
     * A <b>supplier</b>, not a bound bean, for {@code BeeTypeAmounts}'s reason: a {@code /sim reload}
     * rebinds {@code simulator.beeswarm.item.modifier} into a fresh instance, so a captured bean
     * would freeze every upgrade cost and every trade price at boot and a balance edit would need a
     * restart to take effect.
     */
    private final ConfigSupplier<BssModifierConfig> config;

    public BssModifierService(GameObjectService gameObjectService,
                              BeeSwarmPlayerService playerService,
                              ConfigSupplier<BssModifierConfig> config) {
        this.gameObjectService = gameObjectService;
        this.playerService = playerService;
        this.config = config;
    }

    /**
     * A freshly rolled modifier of {@code definitionName}, not yet in anybody's inventory.
     *
     * <p>{@code ItemModifierService.createModifier(statModifierId)} was this plus a random name, and
     * the roll itself is {@link StatItemModifierFactory#create}.
     *
     * <p><b>No {@link Random} is taken anywhere in this class.</b> The roll draws from
     * {@code StatRange}'s own {@code DoubleRange}, exactly as the monolith's
     * {@code IntRange.getRandom()} did, and the crate path's "which modifier does this crate grant"
     * pick is {@code WeightedRandomPicker}'s, which is the platform's. The monolith's
     * {@code ItemModifierService} took no {@code Random} either, because {@code StatRange.random()}
     * never asked one for anything.
     *
     * @throws IllegalStateException if no definition declares {@code definitionName} — the
     *         platform's {@code requireDefinition} message, which names the name
     */
    public BssStatItemModifier roll(String definitionName) {
        return (BssStatItemModifier) gameObjectService.create(definitionName);
    }

    /**
     * A freshly rolled modifier, placed in the player's inventory.
     *
     * <p>The whole of the monolith's "how does a player get a modifier" answer that was not a crate:
     * {@code ItemModifierService} had {@code createModifier} and the crate's
     * {@code PlayerUseLootboxEventListener}, and the crate path on this platform is
     * {@link dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxHandler}, which calls this.
     *
     * <p>Goes through {@link BeeSwarmPlayerService#addItem} because
     * {@code SimulatorPlayerInventory.addItem} is package-private in
     * {@code dev.matswuuu.simulator.player}, which this package is not.
     *
     * @return the modifier, or empty if the player's inventory has no room for it. <b>The modifier
     *         is rolled either way</b>, so an empty answer means the roll was discarded — the crate
     *         that called this must not consume itself on a full inventory, and the caller decides
     *         that; see {@link ModifierLootboxHandler} for how.
     */
    public Optional<BssStatItemModifier> grant(BeeSwarmPlayer player, String definitionName) {
        BssStatItemModifier modifier = roll(definitionName);
        if (!playerService.addItem(player, modifier)) {
            return Optional.empty();
        }
        return Optional.of(modifier);
    }

    /**
     * Sockets {@code modifierId} into {@code slot} of the item equipped in {@code equipmentSlot}.
     *
     * <p>The monolith's {@code ItemModifierService.setItemModifier(user, slotIndex, targetItem,
     * modifier)}, and the shape of its {@code SetItemModifierPayload} — an equipment key, a slot
     * index and a modifier name. The modifier is addressed by UUID rather than by name here; see
     * {@link AttachedItemModifiers}.
     *
     * <p>The monolith replaced whatever was in that slot and handed the displaced modifier back to
     * the inventory, and both happen for free here: the displaced modifier was never removed from
     * the inventory in the first place. So the return value is the <b>displaced</b> modifier, empty
     * when the slot was empty.
     *
     * <p>Refuses — answering empty and changing nothing — when:
     *
     * <ul>
     *   <li>{@code modifierId} is not a modifier the player holds. Answering empty rather than
     *       throwing is the same choice {@code BssEquipment.equip} makes for an unowned item name: an
     *       id from a payload is untrusted input.</li>
     *   <li>the modifier is already socketed into <em>another</em> slot or another item. The monolith
     *       refused this in the menu
     *       ({@code ItemModificationInventoryModal}: {@code getModifiers().containsValue(itemModifier)})
     *       and {@code EquipableItem.getStats()} summed every entry's stats, so one modifier in two
     *       places would have granted twice. Enforced here, in the one place that writes the map.</li>
     *   <li>{@code modifierSlot} is outside {@code 0 … AttachedItemModifiers.SLOTS-1}. The seven are
     *       the monolith's menu buttons; see that class for the donate-gated seventh.</li>
     *   <li>nothing is equipped in {@code equipmentSlot}. Attaching to an empty slot would record a
     *       host name of null and then be permanently inert, because
     *       {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedModifierStats()}
     *       matches the entry's item name against the slot's contents.</li>
     * </ul>
     *
     * <p>Invalidates the stat cache when it writes, and not when it refuses: {@code getStatValue}
     * caches its composed value, so an attach that did not change anything has nothing to
     * invalidate.
     */
    public Optional<BssStatItemModifier> attach(BeeSwarmPlayer player,
                                                  EquipmentSlot equipmentSlot,
                                                  int modifierSlot,
                                                  UUID modifierId) {
        if (!AttachedItemModifiers.isSlotAllowed(modifierSlot)) {
            return Optional.empty();
        }
        String itemName = player.getInventory().getEquipment().get(equipmentSlot);
        if (itemName == null) {
            return Optional.empty();
        }
        BssStatItemModifier modifier = ownedModifier(player, modifierId);
        if (modifier == null || isAttachedElsewhere(player, modifierId, equipmentSlot, modifierSlot)) {
            return Optional.empty();
        }

        AttachedItemModifiers attached =
                player.getInventory().getItemModifiers().computeIfAbsent(
                        equipmentSlot, key -> new AttachedItemModifiers());
        // Rebind to whatever is in the slot now, which is the same answer as `itemName` above and is
        // what makes an entry inert rather than wrong after a swap.
        attached.setItemName(itemName);
        BssStatItemModifier displaced = null;
        UUID existing = attached.getSlots().put(modifierSlot, modifierId);
        if (existing != null && !existing.equals(modifierId)) {
            displaced = ownedModifier(player, existing);
        }
        // After the put, so the cache cannot be repopulated between the two.
        player.invalidateStatCache();
        return Optional.ofNullable(displaced);
    }

    /**
     * Unsockets whatever is in {@code modifierSlot} of {@code equipmentSlot}, leaving it in the
     * player's inventory.
     *
     * <p>The monolith's {@code ItemModifierService.removeItemModifier}, whose
     * {@code items.put(previousModifier.getName(), previousModifier)} is a no-op here because the
     * modifier was never taken out — see the class comment.
     *
     * @return the modifier that was socketed, or empty if the slot was empty
     */
    public Optional<BssStatItemModifier> detach(BeeSwarmPlayer player,
                                                 EquipmentSlot equipmentSlot,
                                                 int modifierSlot) {
        AttachedItemModifiers attached = player.getInventory().getItemModifiers().get(equipmentSlot);
        if (attached == null || attached.getSlots().get(modifierSlot) == null) {
            return Optional.empty();
        }
        BssStatItemModifier removed = ownedModifier(player, attached.getSlots().remove(modifierSlot));
        // Invalidate unconditionally, including when the id no longer resolves: the entry left the
        // map either way, so the composed value changed even if the removed modifier contributed
        // nothing.
        player.invalidateStatCache();
        return Optional.ofNullable(removed);
    }

    /**
     * Raises {@code modifier} by one level if the player can afford it.
     *
     * <p>The monolith's {@code ItemModifierService.upgradeModifier} with its two guards and its
     * charge order intact: refuse at the cap, refuse without the honey, refuse without every upgrade
     * item, and only then spend. The monolith also unequipped every equipment holding this modifier
     * around the level change, through {@code statService.unequipStative} — which on this platform
     * is not needed and not done, because the buffs are read through one provider that rescales on
     * every cache miss; dropping the cache is the whole of it, and it is what
     * {@code BssStatItemModifier.setLevel} callers owe.
     *
     * <p>The cap is {@link BssStatItemModifier#getMaxLevel()}, i.e. the rarity's, so the shipped
     * {@code modifier.yml} decides it.
     *
     * @return whether the level went up
     */
    public boolean upgrade(BeeSwarmPlayer player, BssStatItemModifier modifier) {
        if (modifier == null || modifier.getLevel() >= modifier.getMaxLevel()) {
            return false;
        }
        ModifierRarity rarity = modifier.getRarity();
        if (rarity == null) {
            return false;
        }
        BssModifierConfig prices = config.get();
        Map<String, Long> items = prices.getUpgradeItems().getOrDefault(rarity, Map.of());
        if (!items.isEmpty()) {
            // The refusal the class comment is about. It is here, BEFORE the honey check, so a player
            // is never charged honey for a level this method cannot finish paying for.
            log.error("Player {} cannot upgrade a {} modifier: simulator.beeswarm.item.modifier "
                            + "charges {} item(s) for it ({}) and this platform has no way to spend a "
                            + "partial stack. SimulatorPlayerService's Map<String, Number> overloads "
                            + "are RESOURCES - they call requireResource, which throws for a name no "
                            + "simulator.resource declares - SimulatorPlayerInventory.addItem and "
                            + "removeItem are package-private, and takeItem(GameObject) removes a "
                            + "whole object. The upgrade is refused rather than charged at its honey "
                            + "price alone.",
                    player.getId(), rarity, items.size(), items.keySet());
            return false;
        }

        long honey = prices.getUpgradeHoney().getOrDefault(rarity, 0L);
        if (player.getHoney() < honey) {
            return false;
        }

        // Every check above, every mutation below. A player who cannot afford level 3 loses nothing.
        if (honey > 0) {
            player.setHoney(player.getHoney() - honey);
        }
        modifier.setLevel(modifier.getLevel() + 1);
        // The modifier may be socketed, and its effective stats changed, so the composed value the
        // player reads is stale. setLevel already rescaled; this drops the read cache.
        player.invalidateStatCache();
        return true;
    }

    /**
     * The modifier with that id, if the player holds it and it is one.
     *
     * <p>The {@code instanceof} guard is not paranoia: a UUID from a payload is untrusted input, and a
     * bare cast on one is a way to hand a caller a {@link ClassCastException} from three frames away.
     * {@code BssEquipment.ownedEquipable} is the same guard for the same reason.
     */
    private static BssStatItemModifier ownedModifier(BeeSwarmPlayer player, UUID modifierId) {
        if (modifierId == null) {
            return null;
        }
        return player.getInventory().getItem(modifierId)
                .filter(BssStatItemModifier.class::isInstance)
                .map(BssStatItemModifier.class::cast)
                .orElse(null);
    }

    /**
     * Whether {@code modifierId} is already socketed somewhere other than the slot being written.
     *
     * <p>The monolith refused this in the menu rather than in the service, which is why a modifier
     * could be in two slots whenever the check was bypassed. Enforcing it here means the map cannot
     * hold a double-granting entry no matter which caller writes it — the same reasoning as
     * {@code EquipmentSlot.isArmor()}'s exhaustive switch.
     */
    private static boolean isAttachedElsewhere(BeeSwarmPlayer player, UUID modifierId,
                                               EquipmentSlot equipmentSlot, int modifierSlot) {
        for (Map.Entry<EquipmentSlot, AttachedItemModifiers> entry
                : player.getInventory().getItemModifiers().entrySet()) {
            if (entry.getKey() == equipmentSlot && entry.getValue() != null) {
                UUID inSlot = entry.getValue().getSlots().get(modifierSlot);
                if (modifierId.equals(inSlot)) {
                    return false;
                }
            }
            if (entry.getValue() == null) {
                continue;
            }
            for (UUID attached : entry.getValue().getSlots().values()) {
                if (modifierId.equals(attached)) {
                    return true;
                }
            }
        }
        return false;
    }

}