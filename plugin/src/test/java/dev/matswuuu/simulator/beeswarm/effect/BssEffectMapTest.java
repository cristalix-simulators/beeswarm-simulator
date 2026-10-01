package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.Stat;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BssEffectMap} on its own, without the service around it: the queries the field reader and
 * the stat provider depend on, the {@code shouldBeSaved} split, and the stale-save prune.
 *
 * <h2>Two properties this class exists to hold, and both are silent if they break</h2>
 *
 * <ul>
 *   <li><b>A field effect contributes nothing to {@link #activeStats()}.</b> It does so because its
 *       {@link BssEffectContainer#getBuffs()} is empty and the stats live in
 *       {@link BssFieldEffectContainer#getFieldBuffs()} — by data, not by a condition that could be
 *       forgotten. If that ever changed, a dice rolled on one field would double that player's
 *       pollen everywhere, forever.</li>
 *   <li><b>The persisted half is the saveable half.</b> The monolith's {@code EffectMap} kept
 *       {@code effects} (written to Mongo) beside {@code dirtyEffects} (everything in play), and an
 *       ability's boost is {@code shouldBeSaved() == false}. A save that took {@code values()} would
 *       hand a player back a buff they never earned again on their next login.</li>
 * </ul>
 *
 * <h2>The stale-save prune, and why it is here rather than in the provider</h2>
 *
 * <p>{@link #removeEnded(long)} is the monolith's
 * {@code EffectService.onModLoaded} {@code removeIf(e -> e.getValue().isEnded())}, moved to where
 * this platform's login path can use it. It is here because {@link #activeStats()} deliberately does
 * <em>not</em> filter on time: the stat provider it feeds is registered in
 * {@link BeeSwarmPlayer}'s constructor, which is reached with nothing but a UUID, so there is
 * nowhere to hand it a clock.
 */
class BssEffectMapTest {

    private static final UUID PLAYER_ID = new UUID(33, 4);

    private static final long T0 = 1_700_000_000_000L;

    private static FlatStat pollen(double value) {
        FlatStat stat = new FlatStat();
        stat.setName(BeeStatNames.POLLEN);
        stat.setValue(value);
        return stat;
    }

    private static BssEffectContainer container(String effectId, long durationMillis, boolean saveable) {
        BssEffectContainer container = new BssEffectContainer();
        container.setEffectId(effectId);
        container.setDurationMillis(durationMillis);
        container.setShouldBeSaved(saveable);
        container.begin(T0);
        return container;
    }

    // ------------------------------------------------------------------ queries

    @Test
    void aFreshMapIsEmpty() {
        BssEffectMap map = new BssEffectMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("anything"));
        assertTrue(map.get("anything").isEmpty(), "and get() answers empty rather than null");
        assertTrue(map.effectIds().isEmpty());
        assertTrue(map.persisted().isEmpty());
    }

    @Test
    void aNullRestoreIsTreatedAsNoneRatherThanThrowing() {
        // A stored {"effects": null} makes Jackson call the setter with null rather than leave the
        // key absent, and the field initialiser only covers an absent key.
        BssEffectMap map = new BssEffectMap(null);
        assertTrue(map.isEmpty());
    }

    @Test
    void oneIdCanHoldSeveralContainers() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer first = container("dice-boost", 900_000L, true);
        BssEffectContainer second = container("dice-boost", 900_000L, true);
        map.put(first);
        map.put(second);

        assertEquals(2, map.size(), "size counts containers, not ids");
        assertEquals(1, map.effectIds().size());
        assertEquals(List.of(first, second), List.copyOf(map.get("dice-boost")),
                "and get() answers them in insertion order");
    }

    @Test
    void removalTakesTheIdOutWithItWhenTheLastContainerGoes() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer first = container("a", 1_000L, true);
        BssEffectContainer second = container("a", 1_000L, true);
        map.put(first);
        map.put(second);

        assertTrue(map.remove(first));
        assertTrue(map.containsKey("a"));
        assertFalse(map.remove(first), "removing it twice is false, not a double free");
        assertTrue(map.remove(second));
        assertFalse(map.containsKey("a"), "the empty inner map is gone, so containsKey is honest");
        assertFalse(map.remove(second));
    }

    @Test
    void valuesIsACopyAndNotAView() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer container = container("a", 1_000L, true);
        map.put(container);

        var snapshot = map.values();
        map.remove(container);

        assertEquals(1, snapshot.size(),
                "the expiry loop removes while it iterates, which is the whole reason values() is a "
                        + "fresh list rather than the monolith's inner-map values() view");
        assertTrue(map.isEmpty());
    }

    @Test
    void ofTypeSelectsOnTheContainerClass() {
        BssEffectMap map = new BssEffectMap();
        map.put(container("plain", 1_000L, true));

        BssFieldEffect effect = new BssFieldEffect();
        effect.setEffectId("dice-boost");
        effect.setDurationSeconds(900);
        BssFieldEffectContainer field = effect.toContainer("sunflower");
        map.put(field);

        List<BssFieldEffectContainer> found = map.ofType(BssFieldEffectContainer.class);
        assertEquals(1, found.size());
        assertSame(field, found.get(0));
        assertEquals(2, map.size());
    }

    // ------------------------------------------------------------------ the active stats

    @Test
    void activeStatsCarriesEveryContainersBuffs() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer container = container("a", 1_000L, true);
        container.setBuffs(new java.util.LinkedHashMap<>(java.util.Map.of(
                BeeStatNames.POLLEN, pollen(0.5))));
        map.put(container);

        List<Stat> stats = new ArrayList<>(map.activeStats());
        assertEquals(1, stats.size());
        assertEquals(0.5, stats.get(0).getValue(), 1e-9);
    }

    // ------------------------------------------------------------------ the field / player split

    /**
     * The load-bearing negative. A {@link BssFieldEffectContainer}'s bonus is <b>per field</b>, so
     * it must not reach {@code getStatValue} — and it does not, because its
     * {@link BssEffectContainer#getBuffs()} is empty and {@link BssFieldEffect#toContainer(String)}
     * puts the stat in {@link BssFieldEffectContainer#getFieldBuffs()} instead.
     *
     * <p>The monolith's shape: {@code FieldEffect.getContainer} never set {@code buffs}, and
     * {@code EffectContainer.getStats()} returns {@code buffs}.
     */
    @Test
    void aFieldEffectContributesNothingToTheActiveStats() {
        BssFieldEffect effect = new BssFieldEffect();
        effect.setEffectId("dice-boost");
        effect.setDurationSeconds(900);
        effect.getBuffs().put(BeeStatNames.POLLEN, pollen(3.0));
        BssFieldEffectContainer container = effect.toContainer("sunflower");

        assertTrue(container.getBuffs().isEmpty(),
                "the base buffs are empty: this is the single most consequential line in the "
                        + "effect port, and it is asserted directly");
        assertTrue(container.getStats().isEmpty(), "so HasStats hands the provider nothing");
        assertFalse(container.getFieldBuffs().isEmpty(), "while the per-field buffs are there");
        assertEquals(1, container.allStats().size(),
                "and allStats() still finds the per-field stat, which is what BssEffectService.start "
                        + "enriches - through the same one method a plain container uses");

        BssEffectMap map = new BssEffectMap();
        map.put(container);
        assertTrue(map.activeStats().isEmpty());
    }

    /**
     * The monolith's {@code PollenManager.collectPollen} {@code fieldBoost} term, transcribed:
     * {@code 1 + sum over field containers on this field of their POLLEN buff}.
     */
    @Test
    void fieldBoostSumsOnlyTheNamedField() {
        BssEffectMap map = new BssEffectMap();
        map.put(fieldContainer("dice-boost", "sunflower", 1.0));
        map.put(fieldContainer("dice-boost", "clover", 2.0));
        map.put(fieldContainer("glitter-boost", "sunflower", 4.0));

        assertEquals(5.0, map.fieldBoost("sunflower", BeeStatNames.POLLEN), 1e-9,
                "TWO containers on this field - the dice's 1.0 and the glitter's 4.0 - and they add. "
                        + "1 + 5.0 is the multiplier the monolith's collectPollen built.");
        assertEquals(2.0, map.fieldBoost("clover", BeeStatNames.POLLEN), 1e-9);
        assertEquals(0.0, map.fieldBoost("dandelion", BeeStatNames.POLLEN), 1e-9,
                "a field nothing boosted answers 0, which the caller turns into a multiplier of 1");
    }

    /**
     * Two containers for the same field stack, because {@code FieldEffectManager.execute} can put
     * two of {@code dice-boost} on one field across two presses — except that it stops the previous
     * ones first, which {@link BssFieldEffectServiceTest} covers. The map itself only adds.
     */
    @Test
    void fieldBoostAddsUpTwoContainersOnTheSameField() {
        BssEffectMap map = new BssEffectMap();
        map.put(fieldContainer("dice-boost", "sunflower", 1.0));
        map.put(fieldContainer("dice-boost", "sunflower", 2.0));

        assertEquals(3.0, map.fieldBoost("sunflower", BeeStatNames.POLLEN), 1e-9);
    }

    /**
     * The monolith's expression was
     * {@code getFieldBuffs().get(StatName.POLLEN).multipliedValue()} — an unguarded {@code get} on a
     * map, which NPEs when the container carries a different stat. {@link #fieldBoost} answers
     * {@code 0} instead, and this is why: the reader runs inside a collection funnel under
     * {@code SafeScheduler.guard}, where a throw costs every other bee and every other player their
     * tick.
     */
    @Test
    void fieldBoostAnswersZeroForAStatTheContainerDoesNotCarry() {
        BssEffectMap map = new BssEffectMap();
        BssFieldEffect effect = new BssFieldEffect();
        effect.setEffectId("dice-boost");
        effect.setDurationSeconds(900);
        FlatStat other = new FlatStat();
        other.setName(BeeStatNames.BEE_POLLEN);
        other.setValue(9.0);
        effect.getBuffs().put(other.getName(), other);
        map.put(effect.toContainer("sunflower"));

        assertEquals(0.0, map.fieldBoost("sunflower", BeeStatNames.POLLEN), 1e-9);
        assertEquals(9.0, map.fieldBoost("sunflower", BeeStatNames.BEE_POLLEN), 1e-9);
    }

    /** A plain container is not a field container, so it can never answer a field query. */
    @Test
    void fieldBoostIgnoresNonFieldContainers() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer plain = container("dice-boost", 900_000L, true);
        plain.setBuffs(new java.util.LinkedHashMap<>(java.util.Map.of(
                BeeStatNames.POLLEN, pollen(5.0))));
        map.put(plain);

        assertEquals(0.0, map.fieldBoost("sunflower", BeeStatNames.POLLEN), 1e-9);
    }

    private static BssFieldEffectContainer fieldContainer(String effectId, String field, double value) {
        BssFieldEffect effect = new BssFieldEffect();
        effect.setEffectId(effectId);
        effect.setDurationSeconds(900);
        effect.getBuffs().put(BeeStatNames.POLLEN, pollen(value));
        BssFieldEffectContainer container = effect.toContainer(field);
        container.begin(T0);
        return container;
    }

    // ------------------------------------------------------------------ shouldBeSaved

    @Test
    void onlySaveableContainersArePersisted() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer saved = container("super-smoothie", 1_200_000L, true);
        BssEffectContainer unsaved = container("bear-morph", 30_000L, false);
        map.put(saved);
        map.put(unsaved);

        assertEquals(2, map.size(), "both are running");
        assertEquals(List.of(saved), List.copyOf(map.persisted()),
                "and only the saveable one is in the half a document writes");
    }

    @Test
    void removingTakesTheContainerOutOfBothHalves() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer saved = container("super-smoothie", 1_200_000L, true);
        map.put(saved);
        assertEquals(1, map.persisted().size());

        assertTrue(map.remove(saved));
        assertTrue(map.persisted().isEmpty(), "the monolith's remove took from both maps too");
    }

    /**
     * The monolith's {@code @PersistenceCreator} seeded {@code dirtyEffects} from the persisted map
     * <b>by reference</b>, so the two fields aliased and an unsaved effect restored from a document
     * silently became saved. Here the constructor copies, which makes "restored implies persisted"
     * true by construction.
     */
    @Test
    void aRestoredContainerIsInBothHalves() {
        BssEffectContainer saved = container("super-smoothie", 1_200_000L, true);
        BssEffectMap map = new BssEffectMap(List.of(saved));

        assertEquals(1, map.size());
        assertEquals(1, map.persisted().size());
        assertSame(saved, map.get("super-smoothie").iterator().next());
    }

    // ------------------------------------------------------------------ the stale-save prune

    @Test
    void removeEndedDropsOnlyTheExpiredOnes() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer shortLived = container("stinger", 30_000L, true);
        BssEffectContainer longLived = container("super-smoothie", 1_200_000L, true);
        map.put(shortLived);
        map.put(longLived);

        assertEquals(1, map.removeEnded(T0 + 30_000L),
                "the monolith's `System.currentTimeMillis() >= end`, so 30s into a 30s stinger it is "
                        + "already over");
        assertFalse(map.containsKey("stinger"));
        assertTrue(map.containsKey("super-smoothie"));
        assertTrue(map.persisted().isEmpty() || map.persisted().size() == 1);
    }

    /** An un-begun container has {@code end == 0}, so it is ended and it is dropped. */
    @Test
    void anUnBegunContainerIsAlreadyOver() {
        BssEffectMap map = new BssEffectMap();
        BssEffectContainer never = new BssEffectContainer();
        never.setEffectId("hand-made");
        map.put(never);

        assertEquals(0L, never.getEnd());
        assertEquals(1, map.removeEnded(T0));
    }

    @Test
    void clearEmptiesBothHalves() {
        BssEffectMap map = new BssEffectMap();
        map.put(container("a", 1_000L, true));
        map.put(container("b", 1_000L, false));

        map.clear();

        assertTrue(map.isEmpty());
        assertTrue(map.persisted().isEmpty());
        assertNotNull(map.values());
        assertTrue(map.values().isEmpty());
    }

    /**
     * {@link BssEffectService#restore} is the login-path wrapper around the prune, and it is the
     * documented caller {@code BeeSwarmPlayerDocument.read()} uses. Its whole content is the prune
     * plus a cache drop, and this drives both on a player that really has stats.
     */
    @Test
    void restorePrunesAndInvalidatesOnTheLoginPath() {
        long now = System.currentTimeMillis();
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        // One that is running: begun now, 1200 seconds of super-smoothie left.
        BssEffectContainer live = container("super-smoothie", 1_200_000L, true);
        live.begin(now);
        player.getEffects().put(live);
        // One whose window closed while the player was offline: end is in the past by construction,
        // which is exactly the shape of the bug - and the reason the map cannot filter on time.
        BssEffectContainer stale = container("stinger", 1L, true);
        stale.begin(now - 60_000L);
        player.getEffects().put(stale);

        assertTrue(live.getEnd() > now, "this one is still running");
        assertTrue(stale.isEnded(now));

        assertEquals(1, BssEffectService.restore(player, System.currentTimeMillis()));
        assertFalse(player.getEffects().containsKey("stinger"),
                "a bonus from three hours ago must not be live on the first tick of a session");
        assertTrue(player.getEffects().containsKey("super-smoothie"));
    }
}