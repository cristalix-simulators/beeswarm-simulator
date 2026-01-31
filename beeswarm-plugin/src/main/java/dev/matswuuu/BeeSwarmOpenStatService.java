package dev.matswuuu;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.openstat.IOpenStatService;
import ru.cristalix.core.openstat.game.GameContext;
import ru.cristalix.core.openstat.game.container.GamePlayerStatisticsContainer;
import ru.cristalix.core.openstat.type.StatisticsPeriod;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmOpenStatService {

    private final Set<UUID> hidden = Set.of(
            UUID.fromString("b05e4b16-2b9c-11ee-8a22-a620890c036c")
    );
    private final String season = System.getenv("SEASON_KEY");

    Cache<UUID, Map<String, Double>> statisticsCache = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.HOURS)
            .build();
    IOpenStatService openStatService;

    @Async
    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    public void writeStatistics() {
        var containers = new ArrayList<GamePlayerStatisticsContainer>();
        for (var e : statisticsCache.asMap().entrySet()) {
            var playerId = e.getKey();
            var statistics = e.getValue();
            var container = new GamePlayerStatisticsContainer(
                    playerId,
                    new GameContext("beeswarm", "default", season),
                    statistics
            );
            containers.add(container);
        }

        if (!containers.isEmpty()) {
            openStatService.writeGamePlayerStatistics(containers);
            statisticsCache.invalidateAll();
            log.info("Wrote {} statistics", containers.size());
        }
    }

    @PreDestroy
    public void destroy() {
        writeStatistics();
    }

    @SneakyThrows
    public void addStatistic(UUID playerId, String key, double value) {
        if (hidden.contains(playerId)) return;

        var statisticsMap = statisticsCache.get(playerId, HashMap::new);
        statisticsMap.merge(key, value, Double::sum);
    }

}
