package dev.matswuuu.simulator.beeswarm.field.sprout;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * One growing sprout: which field it is on, which kind it is, how much pollen fills it, and who
 * helped. The monolith's {@code dev.matswuuu.beeswarm.field.sprout.Sprout}, minus three of its
 * eleven fields.
 *
 * <h2>What is gone, and why each went</h2>
 *
 * <ul>
 *   <li><b>{@code reward} — the resolved {@code Collection<? extends AbstractReward>}.</b> The
 *       monolith read the per-field drop table out of its JSON at <em>spawn</em> and stored the
 *       parsed rows on the sprout, then rolled each row's probability and amount at
 *       <em>pop</em>. Keeping the parsed table would move neither roll, but it would mean a sprout
 *       holds a snapshot of a config that {@code /sim reload} can replace underneath it — a sprout
 *       that spawned before a rebalance would pay the old table. So the kind and field names are
 *       kept and the table is resolved at pop: {@link SproutService#pop} is the only reader, and
 *       this class carries nothing it could read stale.</li>
 *   <li><b>{@code worldText} — the Wada hologram reading {@code 0/required}.</b> It was a Wada
 *       world-text object with its own UUID, put on the map at spawn and removed at
 *       {@code removeSprout}, and its UUID went out on the {@code bss:sprout-spawn} payload for
 *       the client to attach a floating label to. A world text is drawn by the client, this
 *       repository's {@code mod} module is a twelve-line entrypoint that draws nothing, and the
 *       construction it was positioned from is gone too — see the next bullet. {@link
 *       SproutSpawnPayload} carries the two numbers the label would have shown
 *       ({@link #getHealth()} and {@link #getRemoveTime()}) so a client has everything except the
 *       coordinates, which is the only part that could not be computed.</li>
 *   <li><b>{@code construction} — the placed blocks.</b> The monolith built it by copying the
 *       blocks of a Wada world-object bounding box ({@code game.world.uniqueBoundingBoxes} in
 *       {@code sprout/sprout-structure.yml}, seven names) and offsetting them from the field's
 *       midpoint. That bounding-box registry does not exist on this platform — it is the same
 *       absent Wada geometry {@code configs/field.yml}'s header records for the sixteen fields'
 *       own midpoints — and inventing a box here would be inventing geometry, which
 *       {@code FieldService}'s class comment and the 20-step grid test both warn about. The blocks
 *       had exactly two readers: the right-click lookup that opened the possible-reward menu, and
 *       the payload that told the client where to draw them. Both are named exclusions in the slice
 *       report.</li>
 * </ul>
 *
 * <p>What is kept is the state that decides who gets paid, which is the whole reason the class
 * exists: {@link #collectedPollen}, {@link #getTotal()}, {@link #getHealth()}, {@link #getSummoner()}
 * and {@link #getRemoveTime()}.
 *
 * <h2>{@link #addCollected(UUID, long)} is the monolith's, and the capping is load-bearing</h2>
 *
 * <pre>{@code
 *     public void addCollected(UUID playerId, long pollen) {
 *         if (total >= health) return;
 *         if (pollen + total >= health) {
 *             collectedPollenMap.merge(playerId, health - total, Long::sum);
 *             total = health;
 *         } else {
 *             collectedPollenMap.merge(playerId, pollen, Long::sum);
 *             total += pollen;
 *         }
 *     }
 * }</pre>
 *
 * <p>The overshoot branch is what makes {@link #getTotal()} exactly {@link #getHealth()} rather than
 * past it, and it credits the overflow only up to what was left. It matters because
 * {@link #getRewardedShare} divides each player's contribution by {@code health} and clamps at one:
 * without the cap a single big collection would leave {@code total > health} and every share below
 * one, so the sprouter's own full-share branch could never be reached.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #addCollected} mutates a {@code HashMap} and two {@code long}s. Its callers are
 * {@link SproutCollectPollenListener} — the pollen funnel, main thread — and the sweep. A
 * concurrent {@code put} on a {@code HashMap} loses entries rather than going stale, so this is not
 * a class to read from the injected {@code executor}.
 */
public final class Sprout {

    private final String field;
    private final long removeTime;
    private final String name;
    private final UUID summoner;
    private final long health;
    private final Map<UUID, Long> collectedPollen = new LinkedHashMap<>();
    private long total;

    /**
     * @param field      the field's name; {@link SproutService#pop} resolves the drop table by it
     * @param removeTime wall-clock millis at which the sweep drops this sprout unfilled, written once
     *                   at spawn as {@code now + fadeTime}
     * @param name       the kind, a {@link SproutName} constant and a key of the config's
     *                   {@code types} map
     * @param summoner   who pressed the summoner, or {@code null} for one the sweep spawned
     * @param health     pollen needed to pop it; {@code (long) required}
     */
    public Sprout(String field, long removeTime, String name, UUID summoner, long health) {
        this.field = field;
        this.removeTime = removeTime;
        this.name = name;
        this.summoner = summoner;
        this.health = health;
    }

    /** The field this sprout is growing on. */
    public String getField() {
        return field;
    }

    /** When the sweep drops this sprout if nobody fills it. Wall-clock millis, absolute. */
    public long getRemoveTime() {
        return removeTime;
    }

    /** The kind. A {@link SproutName} constant, and the key {@link SproutService} pops against. */
    public String getName() {
        return name;
    }

    /**
     * Who summoned it, or {@code null} for a random one.
     *
     * <p>A null summoner is the common case rather than an edge: the sweep spawns a sprout on a
     * random empty field every {@code randomSpawnTime} with no player involved, and
     * {@link SproutService#getRewardedPlayers} reads null as "no bonus for anyone in particular".
     */
    public UUID getSummoner() {
        return summoner;
    }

    /** Pollen needed to pop this sprout. Also the denominator of every player's reward share. */
    public long getHealth() {
        return health;
    }

    /**
     * How much pollen has been poured in, per player, in the order they first contributed.
     *
     * <p>An unmodifiable copy rather than the live map: the three readers are
     * {@link SproutService}'s own {@link #getTotalOf(UUID)} accessor, the pop payout and the
     * {@code bss:sprout-info-upd} payload, and none of them writes. The monolith handed the live
     * {@code HashMap} to three listeners and one payload.
     */
    public Map<UUID, Long> getCollectedPollen() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(this.collectedPollen));
    }

    /** How much of one player's contribution, or zero if they have not contributed. */
    public long getTotalOf(UUID playerId) {
        Long collected = this.collectedPollen.get(playerId);
        return collected == null ? 0L : collected;
    }

    /** How much pollen has been poured in altogether, capped at {@link #getHealth()}. */
    public long getTotal() {
        return total;
    }

    /**
     * Pours pollen in, crediting at most what was still needed.
     *
     * <p>See the class comment; the overflow branch is why {@link #getTotal()} can never exceed
     * {@link #getHealth()}.
     */
    public void addCollected(UUID playerId, long pollen) {
        if (this.total >= this.health) {
            return;
        }
        if (pollen + this.total >= this.health) {
            this.collectedPollen.merge(playerId, this.health - this.total, Long::sum);
            this.total = this.health;
        } else {
            this.collectedPollen.merge(playerId, pollen, Long::sum);
            this.total += pollen;
        }
    }

    @Override
    public String toString() {
        return "Sprout[" + name + " on " + field + ", " + total + "/" + health + "]";
    }

}
