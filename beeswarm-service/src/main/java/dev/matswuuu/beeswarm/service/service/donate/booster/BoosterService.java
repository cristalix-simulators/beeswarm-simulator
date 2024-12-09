package dev.matswuuu.beeswarm.service.service.donate.booster;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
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
public class BoosterService {

    ListMultimap<String, BoosterData> queue = ArrayListMultimap.create();
    Map<String, BoosterData> runningBoosters = new HashMap<>();

    ISocketClient socketClient;
    String socketNamespace;

    private void startBooster(String boosterName) {
        var boosterData = queue.get(boosterName).getFirst();
        var current = System.currentTimeMillis();
        boosterData.setStartTime(current);
        boosterData.setStartTime(current + boosterData.getSecondsDuration());

        queue.remove(boosterName, boosterData);
        runningBoosters.put(boosterName, boosterData);
        socketClient.write(socketNamespace, new BoosterStartPacket<>(boosterData));
    }

    private boolean endBooster(String boosterName) {
        if (!runningBoosters.containsKey(boosterName)) return true;

        var boosterData = runningBoosters.get(boosterName);
        if (System.currentTimeMillis() < boosterData.getEndTime()) return false;

        runningBoosters.remove(boosterName);
        socketClient.write(socketNamespace, new BoosterEndPacket(boosterName));

        return true;
    }

    public void addBooster(BoosterData boosterData) {
        queue.put(boosterData.getBoosterName(), boosterData);
    }

    @Scheduled(fixedRate = 3, timeUnit = TimeUnit.SECONDS)
    public void tick() {
        for (var boosterName : Set.copyOf(queue.keySet()))
            if (endBooster(boosterName)) startBooster(boosterName);
    }

}
