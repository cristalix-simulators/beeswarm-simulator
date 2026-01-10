package dev.matswuuu.beeswarm.service.booster;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.event.*;
import dev.matswuuu.beeswarm.service.discord.NotificationService;
import dev.matswuuu.beeswarm.util.Topics;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.account.IAccountService;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterService {

    public static final String NAMESPACE = System.getenv("SPRUKKIT_SOCKET_NAMESPACE");

    // Key - booster name (global boosters)
    // or player id + booster name (local boosters)
    Map<String, Queue<Booster>> scheduledBoosters = new ConcurrentHashMap<>();
    Map<String, Booster> runningBoosters = new HashMap<>();
    NotificationService notificationService;
    IAccountService accountService;
    ISocketClient socketClient;

    public static String humanReadableFormat(Duration duration) {
        return duration.toString()
                .substring(2)
                .replaceAll("(\\d[HMS])(?!$)", "$1 ")
                .toLowerCase().replace("h", "ч").replace("m", "мин");
    }

    private boolean isRunning(String queueId) {
        return runningBoosters.containsKey(queueId);
    }

    private boolean canExtend(Booster booster) {
        var queueId = booster.getQueueId();
        var runningBooster = runningBoosters.get(queueId);
        if (runningBooster == null) return false;

        return runningBooster.getBuyer().equals(booster.getBuyer()) &&
                !scheduledBoosters.containsKey(queueId);
    }

    @PostConstruct
    public void init() {
        socketClient.registerCapabilities(
                Capability.builder()
                        .className(PlayerBuyBoosterPayload.class.getName())
                        .namespace(NAMESPACE)
                        .build(),
                Capability.builder()
                        .className(PlayerThxBoosterPayload.class.getName())
                        .namespace(NAMESPACE)
                        .build(),
                Capability.builder()
                        .className(BoosterStopPayload.class.getName())
                        .namespace(NAMESPACE)
                        .build()
        );

        socketClient.addListener(PlayerBuyBoosterPayload.class, (_y, payload) -> {
            payload.setResponse(scheduleBooster(payload.getBooster()));
            socketClient.write(NAMESPACE, payload);
        });

        socketClient.addListener(PlayerThxBoosterPayload.class, (_, payload) -> {
            payload.setResponse(playerThx(payload.getPlayerId()));
            socketClient.write(NAMESPACE, payload);
        });

        socketClient.addListener(BoosterStopPayload.class, (_, payload) -> {
            payload.setResponse(stopBooster(payload.getQueueId()));
            socketClient.write(NAMESPACE, payload);
        });

    }

    @Scheduled(fixedRate = 2, timeUnit = TimeUnit.SECONDS)
    public void run() {
        runningBoosters.entrySet().stream()
                .filter(e -> e.getValue().isFinished())
                .toList()
                .forEach(e -> stopBooster(e.getKey()));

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
        if (canExtend(booster)) {
            return extendBooster(queueId, booster.getDuration());
        }

        var queue = scheduledBoosters.get(queueId);

        if (!isRunning(queueId) && queue == null) {
            return startBooster(booster);
        } else {
            if (queue == null) {
                queue = scheduledBoosters.computeIfAbsent(queueId, _ -> new LinkedList<>());
            }

            queue.add(booster);
            log.info("Scheduled booster {}", booster);
            return "scheduled";
        }
    }

    private String startBooster(@NotNull Booster booster) {
        booster.start();
        var queueId = booster.getQueueId();
        runningBoosters.put(queueId, booster);
        socketClient.write(NAMESPACE, new BoosterStartPayload(booster));

        log.info("Start booster {}", booster);

        if (booster.getType() == Booster.Type.GLOBAL) {
            var duration = Duration.ofMillis(booster.getDuration());
            var i18n = Map.of(
                    "red-global-booster", "красной пыльцы",
                    "white-global-booster", "белой пыльцы",
                    "blue-global-booster", "синей пыльцы",
                    "instant-conversion-global-booster", "моментальной конвертации",
                    "luck-global-booster", "удачи"
            );

            accountService.getNameByUuid(booster.getBuyer()).thenAccept(name -> {
                notificationService.sendNotification("Активирован бустер **%s** от **%s** **x%s** длительностью **%s**"
                        .formatted(i18n.get(booster.getName()), name, (int) (booster.getValue()), humanReadableFormat(duration)));
            });
        }

        return "started";
    }

    public String stopBooster(@NotNull String queueId) {
        var booster = runningBoosters.remove(queueId);
        if (booster == null) return "not-found";
        socketClient.write(NAMESPACE, new BoosterEndPayload(booster));

        log.info("Booster {} was stopped", booster);
        return "stopped";
    }

    public String extendBooster(@NotNull String queueId, long extendTime) {
        var booster = runningBoosters.get(queueId);
        booster.extend(extendTime);
        socketClient.write(NAMESPACE, new BoosterExtendPayload(booster));

        log.info("Booster {} was extended. Extend time: {}ms", booster, extendTime);
        return "extended";
    }

    public String playerThx(@NotNull UUID playerId) {
        var boosters = runningBoosters.values().stream()
                .filter(booster -> booster.getType() == Booster.Type.GLOBAL)
                .filter(booster -> booster.getThxPlayers().add(playerId))
                .collect(Collectors.toSet());

        log.info("{} thanked for boosters {}", playerId, boosters);
        socketClient.write(NAMESPACE, new PlayerRewardForBoosterThxPayload(playerId, boosters));
        return boosters.isEmpty() ? "no-thx" : "thx";
    }

}
