package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.stat.Stat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * One player's running effects, keyed by effect id and then by container id. The monolith's
 * {@code dev.matswuuu.beeswarm.effect.EffectMap}, and the reason it existed rather than being a
 * {@code Multimap}.
 *
 * <h2>Two maps, and {@link BssEffect#isShouldBeSaved()} is the only difference</h2>
 *
 * <p>The monolith's {@code EffectMap} carried {@code effects} (written to Mongo) and
 * {@code dirtyEffects} (everything in play, including the unsaved ones). {@link #put} added to both
 * and only wrote the first; {@link #remove} took from both. So an effect with
 * {@code shouldBeSaved() == false} was fully real for the session and gone on restart — which is
 * exactly the pair the monolith needed, because {@code AbstractBoostAbility} was {@code false}
 * (an ability buff lives as long as the swarm that earned it) and the nine stat boosters were
 * {@code true} (a 1200-second super-smoothie must survive a restart).
 *
 * <p>Names here: {@link #active} and {@link #persisted}. "Dirty" was doing two jobs in the monolith
 * — <em>unsaved</em> and <em>in play</em> — and only the first of those is true of a container that
 * was saved, which is the confusing one.
 *
 * <h2>The constructor, and why it differs from the monolith's</h2>
 *
 * <p>The monolith's {@code @PersistenceCreator} took the persisted map and seeded {@code dirtyEffects}
 * from it <b>by reference</b>, so the two fields ended up aliasing the same {@code Map} objects and
 * an unsaved effect restored from a document silently became saved. Here {@link #BssEffectMap(Collection)}
 * copies the restored containers into both maps, which makes "restored implies persisted" true by
 * construction rather than by luck — and it is safe, because only {@code shouldBeSaved} containers
 * are ever written, so everything in a document was saveable by definition.
 *
 * <h2>What the {@code activeStats()} filter does and does not cover</h2>
 *
 * <p>{@link #activeStats()} reads <b>every</b> container, including one whose {@link
 * BssEffectContainer#isEnded(long)} would already be true. It does not filter on time, and that is
 * deliberate: this object is built in {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer}'s
 * field initialiser, and the stat provider it feeds is registered in that class's constructor,
 * which is reached from {@code BeeSwarmPlayerDocument.createPlayer} with nothing but a UUID — so
 * there is nowhere to hand it a clock, and a provider that had to be told what time it is is one
 * more thing to get wrong at the one place that runs once per player.
 *
 * <p>Time therefore enters through exactly two doors, and both are the monolith's:
 * {@link BssEffectService#expireEnded} (the monolith's {@code EffectScheduled.checkEnd}, once a
 * second) and {@link #removeEnded(long)} at document-read time (the monolith's
 * {@code EffectService.onModLoaded}, which did
 * {@code userEffects.entrySet().removeIf(e -> e.getValue().isEnded())}). The cost is that a
 * container which ends while its player is online keeps contributing for up to one expiry period
 * after its end time — at most a second at the shipped {@link BssEffectService#EXPIRY_PERIOD_TICKS}
 * — and the monolith's cost was worse, because it wrote the bonus into the player's own stat object
 * and so never took it back at all until the player logged out.
 */
public class BssEffectMap {

    private final Map<String, Map<UUID, BssEffectContainer>> active = new LinkedHashMap<>();
    private final Map<String, Map<UUID, BssEffectContainer>> persisted;

    public BssEffectMap() {
        this(List.of());
    }

    /**
     * A map holding {@code restored}, in both halves.
     *
     * @param restored what the document held; {@code null} is treated as none, because a stored
     *                 {@code {"effects": null}} calls the setter with {@code null} rather than
     *                 leaving the key absent, and an NPE here would take the player's first login
     *                 rather than degrading to "no effects"
     */
    public BssEffectMap(Collection<BssEffectContainer> restored) {
        this.persisted = new LinkedHashMap<>();
        if (restored == null) {
            return;
        }
        for (BssEffectContainer container : restored) {
            store(container);
            storePersisted(container);
        }
    }

    /**
     * Adds {@code container} to the active set, and to the persisted set when it is saveable.
     *
     * <p>The monolith's {@code EffectMap.put}. It does <b>not</b> begin the clock: a container that
     * arrives already-begun (restored from a document) must keep the window it had, or every login
     * would be a fresh duration.
     */
    public void put(BssEffectContainer container) {
        store(container);
        if (container.isShouldBeSaved()) {
            storePersisted(container);
        }
    }

    /**
     * Removes {@code container} from both sets.
     *
     * @return whether it was there at all, which is the monolith's return value and what lets
     *         {@link BssEffectService#stop} skip the work
     */
    public boolean remove(BssEffectContainer container) {
        boolean removed = unstore(active, container.getEffectId(), container.getId());
        unstore(persisted, container.getEffectId(), container.getId());
        return removed;
    }

    /**
     * Every running container for {@code effectId}, or {@link List#of()} for one that is not
     * running. A fresh list, never the live inner map — the monolith's
     * {@code dirtyEffects.getOrDefault(...).values()} was a <b>live view</b>, and the expiry loop
     * iterated it while removing from it.
     */
    public Collection<BssEffectContainer> get(String effectId) {
        Map<UUID, BssEffectContainer> byId = active.get(effectId);
        return byId == null ? List.of() : new ArrayList<>(byId.values());
    }

    /** Whether any container is running under {@code effectId}. */
    public boolean containsKey(String effectId) {
        Map<UUID, BssEffectContainer> byId = active.get(effectId);
        return byId != null && !byId.isEmpty();
    }

    /** Every effect id with at least one running container. A snapshot, for iteration. */
    public Collection<String> effectIds() {
        return new ArrayList<>(active.keySet());
    }

    /**
     * Every running container, across every effect id.
     *
     * <p>A <b>fresh list</b>, which is what makes {@link BssEffectService#expireEnded} able to remove
     * while it iterates. The monolith got this right by accident — {@code EffectMap.values()} was a
     * {@code stream().toList()} — and it is the reason this class does not hand out a view.
     */
    public Collection<BssEffectContainer> values() {
        List<BssEffectContainer> all = new ArrayList<>();
        active.values().forEach(byId -> all.addAll(byId.values()));
        return all;
    }

    /** Every running container of exactly {@code type}, for {@link #fieldBoost} and its siblings. */
    public <T extends BssEffectContainer> List<T> ofType(Class<T> type) {
        List<T> found = new ArrayList<>();
        for (BssEffectContainer container : values()) {
            if (type.isInstance(container)) {
                found.add(type.cast(container));
            }
        }
        return found;
    }

    /** How many containers are running. Effects, not ids: one id can hold several. */
    public int size() {
        return values().size();
    }

    /**
     * Empties both halves.
     *
     * <p>For {@link dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument#read}
     * to refill the map in place, for {@link #bees}'s reason: the player's map is the live one and
     * the document's rows are not the map. {@link #get(String)} and {@link #values()} both hand back
     * copies, so a caller holding one of them across a {@code clear()} is unaffected.
     */
    public void clear() {
        active.clear();
        persisted.clear();
    }

    public boolean isEmpty() {
        return size() == 0;
    }

    /**
     * The stats {@link BssEffectStatProvider} hands to {@code getStatValue}: every running
     * container's {@link BssEffectContainer#getBuffs()}, flattened.
     *
     * <p><b>A {@link BssFieldEffectContainer} contributes nothing</b>, because its
     * {@link BssEffectContainer#getBuffs()} is empty by construction — see {@link BssFieldEffect}.
     * No filter is needed and none is written, which is the point: the field/player distinction is
     * carried by the data rather than by a condition that could be forgotten.
     *
     * <p>The {@link Stat} instances are the containers' own, not copies, for
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedStats()}'s
     * reason: {@code getStatValue} only reads {@code getValue()} on them.
     */
    public Collection<Stat> activeStats() {
        List<Stat> stats = new ArrayList<>();
        for (BssEffectContainer container : values()) {
            stats.addAll(container.getStats());
        }
        return stats;
    }

    /**
     * The sum of {@code statName} over every running {@link BssFieldEffectContainer} scoped to
     * {@code field} — the monolith's {@code PollenManager.collectPollen} {@code fieldBoost} term,
     * transcribed.
     *
     * <p>Returns {@code 0.0} rather than throwing for a field with no boost, a boost that names a
     * stat this effect does not carry, or an effect whose stat was declared under a name
     * {@code stat.yml} has since dropped. The monolith's expression would have thrown an NPE on the
     * last of those ({@code getFieldBuffs().get(POLLEN).multipliedValue()}), and this method is
     * called from a collection funnel inside a guarded tick, where an NPE costs every other bee and
     * every other player their tick.
     *
     * @see BssFieldEffect for why the consumer of this number is not in this slice
     */
    public double fieldBoost(String field, String statName) {
        double total = 0.0;
        for (BssFieldEffectContainer container : ofType(BssFieldEffectContainer.class)) {
            if (!container.isOnField(field)) {
                continue;
            }
            Stat stat = container.getFieldBuffs().get(statName);
            if (stat != null) {
                total += stat.getValue();
            }
        }
        return total;
    }

    /**
     * Drops every container whose {@link BssEffectContainer#isEnded(long)} is true at {@code now},
     * and returns how many went.
     *
     * <p>The monolith's {@code EffectService.onModLoaded} one-liner
     * ({@code userEffects.entrySet().removeIf(e -> e.getValue().isEnded())}), moved to where this
     * platform's login path can use it:
     * {@link dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument#read}. A
     * container whose window closed while its player was offline must not grant anything on the
     * first tick of their session, and the {@link BssEffectStatProvider} does not filter on time —
     * so this is the only thing standing between a stale save and a permanent buff.
     *
     * <p><b>The caller's cache invalidation is not optional.</b> This method drops containers; the
     * {@code getStatValue} cache is a separate structure and nothing here knows about it.
     * {@link BssEffectService#expireEnded} invalidates after calling this and
     * {@link BssEffectService#restore} exists for the login path, which has no service instance.
     */
    public int removeEnded(long now) {
        List<BssEffectContainer> ended = new ArrayList<>();
        for (BssEffectContainer container : values()) {
            if (container.isEnded(now)) {
                ended.add(container);
            }
        }
        ended.forEach(this::remove);
        return ended.size();
    }

    /**
     * The saveable subset, in insertion order — what a document writes. Only containers with
     * {@link BssEffect#isShouldBeSaved()} are here.
     */
    public Collection<BssEffectContainer> persisted() {
        List<BssEffectContainer> all = new ArrayList<>();
        persisted.values().forEach(byId -> all.addAll(byId.values()));
        return all;
    }

    private void store(BssEffectContainer container) {
        active.computeIfAbsent(container.getEffectId(), _ -> new LinkedHashMap<>())
                .put(container.getId(), container);
    }

    private void storePersisted(BssEffectContainer container) {
        persisted.computeIfAbsent(container.getEffectId(), _ -> new LinkedHashMap<>())
                .put(container.getId(), container);
    }

    private static boolean unstore(Map<String, Map<UUID, BssEffectContainer>> map,
                                   String effectId,
                                   UUID containerId) {
        Map<UUID, BssEffectContainer> byId = map.get(effectId);
        if (byId == null) {
            return false;
        }
        boolean removed = byId.remove(containerId) != null;
        if (byId.isEmpty()) {
            map.remove(effectId);
        }
        return removed;
    }
}