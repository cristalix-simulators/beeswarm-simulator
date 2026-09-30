package dev.matswuuu.simulator.beeswarm.quest;

import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.statistic.IPlayerStatisticService;

import java.util.Objects;
import java.util.UUID;

/**
 * The production {@link LeaderboardWriter}: one {@code addStatistic} call against the platform's
 * Mongo-backed statistic service.
 *
 * <h2>The {@code ru.cristalix.core} boundary is this class, deliberately</h2>
 *
 * <p>{@link IPlayerStatisticService} comes from {@code ru.cristalix.core:bukkit-api}, which is on
 * the {@code :plugin} <em>compile</em> classpath (transitively, through the platform plugin jar)
 * and must never be on the <em>test</em> classpath: it bundles a pre-2.12
 * {@code com.fasterxml.jackson.annotation} and every Jackson test in this project dies with
 * {@code NoSuchFieldError}. Keeping the type behind {@link LeaderboardWriter} is what lets
 * {@link CollectionProgressBridge} and its tests run without it. <b>No test may name this
 * class</b> — loading it is a {@code NoClassDefFoundError} by design, not a bug to fix.
 *
 * <h2>{@code addStatistic} is the write half of what {@code LeaderboardService} reads</h2>
 *
 * <p>{@code LeaderboardService} is read-only by construction: it holds an
 * {@code IPlayerStatisticService}, constructs a {@code MongoPlayerStatisticService} over it, and
 * calls {@code requestRating(criterion, limit, period)} on a timer. It registers that instance in
 * the {@code CoreApi} service registry, so this class takes the service by constructor rather than
 * looking it up — the composition root already has a {@code protected LeaderboardService} to read
 * it from, and a constructor argument is the only shape a test could ever substitute.
 *
 * <p>So a criterion is <b>the same string</b> in both directions: this writes
 * {@code addStatistic(playerId, criterion, amount)} and the board declares
 * {@code criterion: <that same string>}. The period is not ours to choose — {@code addStatistic}
 * takes none, and {@code LeaderboardDefinition.statisticPeriod} decides which document a board
 * reads.
 *
 * <h2>The future is not joined, and an exception is logged rather than thrown</h2>
 *
 * <p>{@code addStatistic} returns a {@code CompletableFuture} and this method returns before it
 * completes. Joining would put a Mongo round trip inside the collection funnel, on the server
 * tick, where it would stall every player rather than the one who just collected — so
 * {@code CollectionProgressBridge} hands the call to the injected virtual-thread executor and this
 * class only has to make sure a rejection is not lost.
 *
 * <p>{@code exceptionally} rather than {@code join}/{@code get}: a failed leaderboard write is
 * cosmetic — the player's pollen and honey were already banked, in memory, before this was called
 * — and propagating it would abort the very collection that produced the income, so
 * {@code SafeScheduler.guard} would skip every other bee and player for that tick. The same
 * argument {@code PollenConversionService.stopConverting} makes about a missing handler. A board
 * that quietly does not update is a visible defect; a lost tick is not.
 */
@Slf4j
public class StatisticLeaderboardWriter implements LeaderboardWriter {

    private final IPlayerStatisticService statisticService;

    public StatisticLeaderboardWriter(IPlayerStatisticService statisticService) {
        this.statisticService = Objects.requireNonNull(statisticService, "statisticService");
    }

    /**
     * {@inheritDoc}
     *
     * <p>The {@code double} boxes to a {@code Double}, which selects the
     * {@code addStatistic(UUID, String, Number)} overload over the {@code Object} one — the pair
     * differ only in the third parameter and {@code Number} is the more specific match, so this
     * resolves to the numeric one without a cast.
     */
    @Override
    public void add(UUID playerId, String criterion, double amount) {
        statisticService.addStatistic(playerId, criterion, amount)
                .exceptionally(throwable -> {
                    log.error("Leaderboard criterion '{}' was not recorded for player {}. The board "
                                    + "will be short by {} until the next successful write.",
                            criterion, playerId, amount, throwable);
                    return null;
                });
    }

}
