package dev.matswuuu.simulator.beeswarm.passive;

import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Which of a player's passives are switched on: the rule the monolith spread over
 * {@code EquipableItem.getPassiveAbilities()}, {@code EquipableItem.getAllPassiveAbilities()} and
 * {@code User.hasPassiveAbility}, in one place.
 *
 * <h2>The rule is six-of-seven, and it is per equipped item</h2>
 *
 * <p>The monolith:
 *
 * <pre>{@code
 *   EquipableItem.PASSIVE_COUNT = 6;
 *   Map<PassiveAbility, Integer> getAllPassiveAbilities() {   // counts across THIS item's modifiers
 *       countMap.merge(passive, 1, Integer::sum);
 *   }
 *   Set<PassiveAbility> getPassiveAbilities() {              // then threshold it
 *       return getAllPassiveAbilities().entrySet().stream()
 *               .filter(e -> e.getValue() >= PASSIVE_COUNT)
 *               .map(Map.Entry::getKey).collect(Collectors.toSet());
 *   }
 * }</pre>
 *
 * <p>so <b>a passive is granted by one item carrying six modifiers that all name it</b>, not by six
 * modifiers spread over a hat and a net. {@link #active} is therefore a union over
 * {@link EquipmentSlot}s of a per-slot threshold, and not one threshold over the whole player:
 * aggregating first would grant passives the monolith never did, and a weaker rule that looks
 * stronger is exactly the shape of defect this port keeps being bitten by.
 *
 * <h2>Why nothing is stored, which is the one structural difference from the monolith</h2>
 *
 * <p>{@code User.passiveAbilities} was a {@code @Transient Map<PassiveAbility, PassiveAbilityData>}
 * — <b>not persisted</b> — recomputed only by {@code User.setEquipment} and
 * {@code User.removeEquipment}. So the monolith's own answer was "derive it from the equipped
 * modifiers", and it kept a cache that had to be invalidated at every equip, at every unequip, and
 * at every place a modifier was attached or detached.
 *
 * <p>Here it is derived on every read, from
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedModifierPassiveCounts(EquipmentSlot)}
 * — the reader that is the other half of this slice. The consequences are worth stating because
 * they are all improvements that fall out of the shape rather than out of extra code:
 *
 * <ul>
 *   <li><b>No cache to invalidate.</b> {@code SimulatorPlayer.getStatValue} caches stat reads and
 *       needs an explicit invalidation for a cache the modifier family does not have; the modifier
 *       <em>stats</em> already pay that cost, and the passives now pay none.</li>
 *   <li><b>No document field.</b> {@code BeeSwarmPlayerDocument} is unchanged by this slice, and
 *       there is no data migration and no stored shape to be wrong about.</li>
 *   <li><b>It fixes a refcount bug rather than reproducing it.</b> The monolith's
 *       {@code setEquipment} added the new item's passives and then removed
 *       {@code previousItem.getPassiveAbilities()} with no check that the previous item was what
 *       granted them, so unequipping a hat took away a frost walk that a net was also granting.
 *       A derived union cannot express that, and reproducing it would have meant writing a cache in
 *       order to reproduce it.</li>
 * </ul>
 *
 * <p>The cost is a small amount of work per read: a walk of the equipment map, the modifier map and
 * each attached modifier's passive set. {@link dev.matswuuu.simulator.beeswarm.passive.WalkingPassiveService}
 * does it at {@link
 * dev.matswuuu.simulator.beeswarm.passive.WalkingPassiveService#PERIOD_TICKS} twice a second per
 * player, which is the same order of work as the sweep's own flower lookup.
 *
 * <h2>{@link #PASSIVE_COUNT} is six and not five, and not seven</h2>
 *
 * <p>Six is {@code EquipableItem.PASSIVE_COUNT} verbatim, and it is a threshold against a maximum of
 * seven: {@link dev.matswuuu.simulator.beeswarm.item.modifier.AttachedItemModifiers#SLOTS} is the
 * monolith's seven modifier buttons. So a passive is reachable but demands six of seven slots
 * filled with modifiers that all name it — which is a deliberate, extreme, balance requirement and
 * is reproduced rather than softened.
 *
 * <p>Nothing on this platform can fill six of them yet: the only producer is
 * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService#attach}, whose callers
 * were client payloads on a {@code bss:} channel this port has no client for. So on a live server
 * today {@link #active} answers empty for every player. That is the honest state of the chain and
 * it is <b>the same shape as the modifier stats beside it</b> —
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedModifierStats()}
 * has been equally unreachable since the modifier slice. What is new is that the <em>rule</em> now
 * exists and is asserted, so the wave that makes attaching reachable needs no passive work at all.
 *
 * <h2>{@link #data} hands out a fresh object every call, and that is not the monolith's answer</h2>
 *
 * <p>{@code User.getPassiveAbility} returned the stored instance, so a caller could mutate it and a
 * later reader would see the change. Nothing here stores one, so each call builds a new
 * {@link PassiveAbilityData} — which happens to be indistinguishable from the monolith's, because
 * <b>nothing in the monolith ever wrote one of these fields except {@code FlowerSoulService}</b>, and
 * that service is excluded (its only caller is a {@code PlayerCollectPollenEvent} listener). See
 * {@link PassiveAbilityData} for the grep that establishes it.
 */
public final class PassiveAbilityGrants {

    /**
     * How many modifiers on <b>one</b> equipped item must name the same passive before the player
     * has it. The monolith's {@code EquipableItem.PASSIVE_COUNT}, verbatim.
     *
     * <p>Not a tuning value to be lowered: see the class comment on why it is not five and why it
     * is not seven.
     */
    public static final int PASSIVE_COUNT = 6;

    private PassiveAbilityGrants() {
    }

    /**
     * Whether one passive is switched on, and {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer#hasPassiveAbility}
     * is the name the callers use.
     *
     * <p>Never throws. Every step of the walk is a map lookup on state the player owns, and a
     * modifier the player no longer holds contributes nothing rather than failing — the same
     * degradation {@link
     * dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedModifierStats()}
     * documents for an id that resolves to nothing.
     */
    public static boolean hasPassiveAbility(BeeSwarmPlayer player, PassiveAbility ability) {
        if (player == null || ability == null) {
            return false;
        }
        for (EquipmentSlot slot : player.getInventory().getEquipment().keySet()) {
            if (counts(player, slot).getOrDefault(ability, 0) >= PASSIVE_COUNT) {
                return true;
            }
        }
        return false;
    }

    /**
     * Every passive the player has, in the enum's own declaration order.
     *
     * <p>The union of the per-slot thresholded sets, which is what
     * {@code User.passiveAbilities} was after {@code setEquipment} had run — see the class comment
     * for the refcount bug this deliberately does not reproduce.
     *
     * <p>An {@link EnumSet}, so the iteration order is the enum's and a payload built from it is
     * stable between two sends.
     */
    public static Set<PassiveAbility> active(BeeSwarmPlayer player) {
        Set<PassiveAbility> granted = EnumSet.noneOf(PassiveAbility.class);
        if (player == null) {
            return granted;
        }
        for (EquipmentSlot slot : player.getInventory().getEquipment().keySet()) {
            Map<PassiveAbility, Integer> slotCounts = counts(player, slot);
            for (PassiveAbility ability : PassiveAbility.values()) {
                if (slotCounts.getOrDefault(ability, 0) >= PASSIVE_COUNT) {
                    granted.add(ability);
                }
            }
        }
        return granted;
    }

    /**
     * A fresh {@link PassiveAbilityData} for an active passive, or {@code null} for an inactive one.
     *
     * <p>{@code null} is the answer the monolith's caller expected:
     * {@code FlowerSoulService.addSoul} opened with {@code if (soulAbility == null) return;}. See the
     * class comment for why it is a fresh object rather than a stored one.
     */
    public static PassiveAbilityData data(BeeSwarmPlayer player, PassiveAbility ability) {
        return hasPassiveAbility(player, ability) ? new PassiveAbilityData() : null;
    }

    /**
     * One equipped item's modifier passive counts: the monolith's
     * {@code EquipableItem.getAllPassiveAbilities()}, verbatim.
     *
     * <p>Per slot rather than per player, and that is the whole of the difference — see the class
     * comment.
     */
    private static Map<PassiveAbility, Integer> counts(BeeSwarmPlayer player, EquipmentSlot slot) {
        return player.getInventory().getEquippedModifierPassiveCounts(slot);
    }

}