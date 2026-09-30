package dev.matswuuu.simulator.beeswarm.quest;

import java.util.UUID;

/**
 * The one method {@link CollectionProgressBridge} needs from the platform's leaderboard machinery.
 *
 * <h2>Why a port rather than a direct call</h2>
 *
 * <p>There is no {@code addLeaderboardData} on this platform. The monolith's
 * {@code playerService.addLeaderboardData(user, key, amount)} has no counterpart, and
 * {@code LeaderboardService} is <b>read-only</b>: it ranks by
 * {@code IPlayerStatisticService.requestRating(criterion, limit, period)} and never writes. The
 * write lives one layer down, on the statistic service, and that type is
 * {@code ru.cristalix.core.statistic.IPlayerStatisticService} — a {@code ru.cristalix.core} type,
 * and {@code ru.cristalix.core:bukkit-api} may not go on the {@code :plugin} test classpath
 * because it bundles a pre-2.12 {@code com.fasterxml.jackson.annotation} and breaks every Jackson
 * test with {@code NoSuchFieldError}.
 *
 * <p>So a bridge typed on the statistic service could not be <em>tested</em>, and this project's
 * standing rule is that a wiring nobody can test is a wiring that will silently stop working. The
 * interface is one method wide and names no platform type; the only class that touches
 * {@code ru.cristalix.core} is {@link StatisticLeaderboardWriter}, which no test loads.
 * {@link RecordingLeaderboardWriter} is the other implementation, and it is what makes the
 * attribution assertions possible at all.
 *
 * <p>This is the same shape as the platform's own {@code LootBoxCurrencyAdapter} family, for the
 * same reason: a narrow port over a server-only dependency.
 *
 * <h2>Implementations must not block, and must not throw</h2>
 *
 * <p>{@link CollectionProgressBridge} calls this from inside the collection funnel, on the server
 * tick. A Mongo round trip there would stall the tick for every player on the server, so
 * {@link StatisticLeaderboardWriter} dispatches to the injected executor and this contract is
 * "enqueue and return". An implementation that throws would abort the collection that reported
 * the income, so implementations swallow and log instead — see
 * {@link StatisticLeaderboardWriter} for the argument.
 */
@FunctionalInterface
public interface LeaderboardWriter {

    /**
     * Adds {@code amount} to {@code criterion} for {@code playerId}. A criterion is a key on the
     * player's statistic document, and it is what a {@code LeaderboardDefinition.criterion} ranks
     * by — so an unrecorded criterion is a board that can never be filled, retroactively.
     *
     * @param amount the increment. Callers pass only what the player actually received, never a
     *               pre-conversion total and never a clamped-away remainder; see
     *               {@link CollectionProgressBridge} for why that distinction is load-bearing
     */
    void add(UUID playerId, String criterion, double amount);

}
