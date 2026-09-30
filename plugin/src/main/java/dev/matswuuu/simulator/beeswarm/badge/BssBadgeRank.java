package dev.matswuuu.simulator.beeswarm.badge;

import java.util.Optional;

/**
 * The eight ranks a badge climbs, the monolith's
 * {@code dev.matswuuu.beeswarm.data.badge.BadgeRank} verbatim, in order:
 * {@code JUNIOR CADET HOTSHOT ACE MASTER GRANDMASTER IMMORTAL ARCHON}.
 *
 * <h2>There is one of these, not two</h2>
 *
 * <p>The monolith declared {@code BadgeRank} once, in {@code beeswarm-constants}, and both halves
 * used it: the plugin's {@code badge.data.BadgeData} typed its persisted rank with it and the
 * plugin's {@code BadgeMenu} read {@code BadgeRank.values()} to compute the next ordinal. The pair
 * that <em>did</em> duplicate is {@code BadgeData} — a mutable persisted entity in
 * {@code beeswarm-plugin} and an immutable network DTO in {@code beeswarm-constants} — and
 * {@code BssBadgeData} here is the first of those; the second has no port because the badge menu
 * is not being built. See {@code BssBadgeService} for the whole duplication argument.
 *
 * <h2>The ordinal is the contract, and it is why the ranks are an enum and not a number</h2>
 *
 * <p>Two lists in {@link BssBadgeDefinition} are indexed by rank ordinal, and they are indexed
 * <b>differently</b>, which is the single most mistake-prone thing in this subsystem:
 *
 * <ul>
 *   <li>{@code requirementValues.get(r)} is the amount of progress needed to <b>leave</b> rank
 *       {@code r}. So it is defined for {@code r = 0 … 6} and there is no entry for
 *       {@code ARCHON}, which is the rank a player stops at.</li>
 *   <li>{@code buffs.get(r - 1)} is the bonus a player <b>holds at</b> rank {@code r}. So it is
 *       defined for {@code r = 1 … 7} and {@code JUNIOR} holds nothing.</li>
 * </ul>
 *
 * <p>Both therefore have {@link #PROMOTIONS} = {@link #values()}{@code .length - 1} entries, which
 * is what {@link BssBadgeConfig} checks at boot. The monolith's
 * {@code GamePlayerInitializeBadgeListener} and {@code BadgeService.reward} agree on this — the
 * login listener adds {@code buffValues.get(ordinal - 1)} and the promotion adds
 * {@code buffValues.get(ordinal)} minus {@code buffValues.get(ordinal - 1)} — so the two
 * independent paths in the monolith are what the off-by-one was checked against, and both land on
 * the same reading. Getting it wrong grants a neighbouring rank's bonus, which is silent.
 */
public enum BssBadgeRank {

    JUNIOR,
    CADET,
    HOTSHOT,
    ACE,
    MASTER,
    GRANDMASTER,
    IMMORTAL,
    ARCHON;

    /**
     * How many times a badge can be promoted, and therefore how many entries each of
     * {@link BssBadgeDefinition}'s two per-rank lists has to hold.
     */
    public static final int PROMOTIONS = values().length - 1;

    /**
     * The next rank, or empty at {@link #ARCHON} — the top.
     *
     * <p>The monolith's {@code BadgeService.nextBadge} wrote this as
     *
     * <pre>{@code
     *     var values = BadgeRank.values();
     *     if (currentOrdinal == values.length - 1) {
     *         badgeData.setState(QuestState.FINISHED);
     *         return badgeData;
     *     }
     *     return new BadgeData(badgeData.getName(), values[currentOrdinal + 1]);
     * }</pre>
     *
     * <p>which returns the badge unchanged at the top and a <b>brand new, zeroed</b>
     * {@code BadgeData} otherwise. The zeroing is load-bearing and is not an accident: the monolith's
     * per-rank thresholds <em>increase</em> (1 000 000, then 10 000 000, then 100 000 000), so
     * progress is progress <em>within the current rank</em> and is consumed by the promotion. A
     * cumulative reading would make the first threshold trivially satisfied and the last one
     * unreachable in any reasonable playtime. {@link BssBadgeService#record} reproduces the zeroing
     * deliberately, and {@code configs/badge.yml} says so where a reader of the numbers will see it.
     */
    public Optional<BssBadgeRank> next() {
        return ordinal() >= PROMOTIONS ? Optional.empty() : Optional.of(values()[ordinal() + 1]);
    }

    /**
     * The index into {@code buffs} for the bonus held at this rank, or {@code -1} for
     * {@link #JUNIOR}, which holds none.
     *
     * <p>Exposed as the shift rather than hidden inside the service so that the off-by-one is one
     * named method rather than an arithmetic expression repeated at three call sites.
     */
    public int buffIndex() {
        return ordinal() - 1;
    }

}
