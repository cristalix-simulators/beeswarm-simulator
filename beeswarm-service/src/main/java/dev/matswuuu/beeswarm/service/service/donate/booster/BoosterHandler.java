package dev.matswuuu.beeswarm.service.service.donate.booster;

import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterType;
import dev.matswuuu.beeswarm.data.donate.booster.PollenBoosterData;
import dev.matswuuu.beeswarm.socket.packet.donate.booster.BoosterEndPacket;
import dev.matswuuu.beeswarm.socket.packet.donate.booster.BoosterStartPacket;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.network.ISocketClient;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterHandler {

    List<BoosterData> queue = new ArrayList<>();
    Map<String, BoosterData> runningBoosters = new HashMap<>();
    Collection<BoosterService> boosterServices;

    ISocketClient socketClient;
    String socketNamespace;

    private void startBooster(String key, BoosterData boosterData) {
        if (runningBoosters.containsKey(key)) return;

        var current = System.currentTimeMillis();
//        boosterData.setStartTime(current);
//        boosterData.setEndTime(
//                current + TimeUnit.SECONDS.toMillis(boosterData.getSecondsDuration()));

        boosterData.setStartTime(current);
        boosterData.setEndTime(current + 10_000);

        queue.remove(boosterData);
        runningBoosters.put(key, boosterData);
        // todo: remove costyl
        socketClient.write(socketNamespace, new BoosterStartPacket(key, (PollenBoosterData) boosterData));
    }

    private void endBooster(String key, BoosterData boosterData) {
        var endTime = boosterData.getEndTime();
        if (endTime == -1 || System.currentTimeMillis() < endTime) return;

        runningBoosters.remove(key);
        socketClient.write(socketNamespace, new BoosterEndPacket(key));
    }

    public void addBooster(BoosterData boosterData) {
        queue.add(boosterData);
    }

    @Scheduled(fixedRate = 3, timeUnit = TimeUnit.SECONDS)
    public void tick() {
        for (var boosterService : boosterServices) {
            for (var boosterData : Set.copyOf(runningBoosters.values())) {
                if (!boosterService.boosterMatch(boosterData)) continue;

                var key = boosterService.getKey(boosterData);
                endBooster(key, boosterData);
            }

            for (var boosterData : List.copyOf(queue)) {
                if (!boosterService.boosterMatch(boosterData)) continue;

                var key = boosterService.getKey(boosterData);
                startBooster(key, boosterData);
            }
        }
    }

}
