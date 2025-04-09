package dev.matswuuu.beeswarm.service.booster.service;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.util.BoosterConstants;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterService {

    // Key - booster name (global boosters)
    // or player id + booster name (local boosters)
    Map<String, Queue<Booster>> scheduledBoosters = new HashMap<>();
    Map<String, Booster> runningBoosters = new HashMap<>();
    KafkaTemplate<String, Object> kafkaTemplate;

    private boolean isRunning(String queueId) {
        return scheduledBoosters.containsKey(queueId);
    }

    private boolean canExtend(String queueId) {
        return !scheduledBoosters.containsKey(queueId);
    }

    @Scheduled(fixedRate = 2, timeUnit = TimeUnit.SECONDS)
    public void run() {
        runningBoosters.entrySet().stream()
                .filter(e -> e.getValue().isFinished())
                .forEach(e -> {
                    var queueId = e.getKey();
                    stopBooster(queueId);
                    runningBoosters.remove(queueId);
                });

        var iterator = scheduledBoosters.entrySet().iterator();
        while (iterator.hasNext()) {
            var e = iterator.next();
            if (runningBoosters.containsKey(e.getKey())) continue;

            var queue = e.getValue();
            var booster = queue.poll();
            assert booster != null : "queue booster is null";
            startBooster(booster);

            if (queue.isEmpty()) iterator.remove();
        }
    }

    public String scheduleBooster(@NotNull Booster booster) {
        var queueId = booster.getQueueId();
        if (isRunning(queueId) && canExtend(queueId)) {
            return extendBooster(queueId, booster.getDuration());
        }

        var queue = scheduledBoosters.computeIfAbsent(queueId, _ -> new LinkedList<>());

        if (!isRunning(queueId) && queue.isEmpty()) {
            return startBooster(booster);
        } else {
            queue.add(booster);
            log.info("Scheduled booster {}", booster);
            return "scheduled";
        }
    }

    public String startBooster(@NotNull Booster booster) {
        booster.start();
        var queueId = booster.getQueueId();
        runningBoosters.put(queueId, booster);
        kafkaTemplate.send(BoosterConstants.BOOSTER_START, booster);

        log.info("Start booster {}", booster);
        return "started";
    }

    public String stopBooster(@NotNull String queueId) {
        if (!isRunning(queueId)) return "not-found";
        var booster = runningBoosters.remove(queueId);
        kafkaTemplate.send(BoosterConstants.BOOSTER_END, queueId);

        log.info("Booster {} was stopped", booster);
        return "stopped";
    }

    public String extendBooster(@NotNull String queueId, long extendTime) {
        var booster = runningBoosters.get(queueId);
        booster.extend(extendTime);
        kafkaTemplate.send(BoosterConstants.BOOSTER_EXTEND, booster);

        log.info("Booster {} was extended. Extend time: {}ms", booster, extendTime);
        return "extended";
    }

    public String thxForBooster(UUID playerId, String queueId) {
        if (!isRunning(queueId)) return "not-found";

        var answer = "already-thx";
        for (var booster : runningBoosters.values()) {
            var thxPlayers = booster.getThxPlayers();
            if (thxPlayers.add(playerId)) answer = "thx";
        }

        return answer;
    }

}
