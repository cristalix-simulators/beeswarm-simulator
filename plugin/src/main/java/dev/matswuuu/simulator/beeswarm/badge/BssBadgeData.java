package dev.matswuuu.simulator.beeswarm.badge;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One player's progress on one badge: the rank they hold and the progress toward the next one.
 *
 * <h2>This is the monolith's {@code badge.data.BadgeData}, and not the other one</h2>
 *
 * <p>The monolith declared <b>two</b> classes called {@code BadgeData}, and the pair is the
 * duplication hazard this port had to resolve before writing anything. They are not two copies of
 * the same thing, and reading them as such is the mistake:
 *
 * <ul>
 *   <li>{@code beeswarm-plugin/…/badge/data/BadgeData.java} — mutable, {@code @Data}, a no-arg
 *       constructor, a {@code double completed} and a {@code QuestState}, and the type of
 *       {@code User.badges}' values. It is <b>persisted player state</b>, and it is this class.</li>
 *   <li>{@code beeswarm-constants/…/data/badge/BadgeData.java} — immutable, {@code @Value},
 *       {@code @Builder}, carrying {@code imagePath}, {@code buff}, {@code buffValue},
 *       {@code required} and a rank, and holding three i18n formatters. It is <b>the payload the
 *       server sends to open the badge menu</b>: {@code plugin BadgeMenu.getData} builds one from a
 *       persisted entry plus its config entry, and the mod's {@code Badge} view renders it.</li>
 * </ul>
 *
 * <p>How the pair was established to be a projection rather than a fork: the constants one is
 * imported by {@code beeswarm-mod-ui}'s {@code Badge}, {@code BadgeMenu} and
 * {@code BadgeMenuOpenPayloadListener} and by nothing else; the plugin one is imported by
 * {@code BadgeService}, {@code GamePlayerInitializeBadgeListener} and {@code User} and by nothing
 * else; and the plugin's {@code BadgeMenu} is the only thing that converts between them. The
 * second class is therefore the wire shape of a UI this port is not building, and there is no port
 * for it — a badge menu slice builds its own payload from
 * {@link BssBadgeDefinition} and {@code BssBadgeData}, and the constants class goes with it.
 *
 * <h2>{@code state} is gone, and the class comment's proof is the two fields that stayed</h2>
 *
 * <p>The monolith's third field was a {@code QuestState} — {@code IN_PROGRESS}, {@code COMPLETED} or
 * {@code FINISHED} — set in two places from {@code rank}, {@code completed} and the config's
 * thresholds, and persisted alongside them. It is derivable: a badge is finished when its rank has
 * no next one, complete when its {@code completed} has reached
 * {@code requirementValues[rank.ordinal()]}, and in progress otherwise. A persisted derivable field
 * is a field that can disagree with the thing it derives from, and nothing in the monolith ever
 * recomputed it — so a threshold edited in {@code badge.yml} left every existing player in a state
 * that no longer matched their number.
 *
 * <p>There is deliberately no {@code stateOf} method either, because that would put the derivation
 * in one place the menu could forget to call. It is a reader of {@code rank} and {@code completed},
 * and {@code BssBadgeWiringTest.everyRankAndEveryThresholdAreReachableByTheStoredTwoFields} walks
 * all eight ranks and all seven thresholds of all twenty-three badges to prove the pair is enough.
 *
 * <h2>Mutable with a no-arg constructor, for the same reason {@code BeeEntry} is</h2>
 *
 * <p>The load path calls {@code objectMapper.convertValue(document.toMap(), getDocumentClass())},
 * which constructs entries reflectively. {@link #copy()} is how the document takes a value snapshot
 * instead of aliasing the player's live instance, which is the same deliberate choice
 * {@code BeeSwarmPlayerDocument} makes for bees and for the equipment map.
 */
@Data
@NoArgsConstructor
public class BssBadgeData {

    /** The badge's name, and the key of the map this entry lives in. */
    private String name;

    /** The rank held. {@code JUNIOR} is where every badge starts. */
    private BssBadgeRank rank = BssBadgeRank.JUNIOR;

    /**
     * Progress toward leaving {@link #rank}, <b>consumed</b> by a promotion rather than accumulated
     * across them.
     *
     * <p>A {@code double} because the monolith's was, and because every shipped threshold is exactly
     * representable: the largest is {@code 500 000 000 000} for {@code mountain}, comfortably under
     * {@code 2^53}. Accumulating honey into it over a long session is the only way to lose
     * precision, and it loses it in the last bits of a number that is already far past the point
     * where the next threshold is distinguishable.
     */
    private double completed;

    public BssBadgeData(String name, BssBadgeRank rank) {
        this(name, rank, 0.0);
    }

    public BssBadgeData(String name, BssBadgeRank rank, double completed) {
        this.name = name;
        this.rank = rank;
        this.completed = completed;
    }

    /**
     * A detached duplicate, so a document never shares a {@code BssBadgeData} with a player and a
     * later change to one is not visible through the other.
     */
    public BssBadgeData copy() {
        return new BssBadgeData(name, rank, completed);
    }

}
