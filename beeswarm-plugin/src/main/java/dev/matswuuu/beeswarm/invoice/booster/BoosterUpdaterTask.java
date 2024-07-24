package dev.matswuuu.beeswarm.invoice.booster;

import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;

@Scheduler
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BoosterUpdaterTask implements Runnable {

    BoosterService boosterService;
    @Qualifier("boosters")
    Map<String, BoosterData> boosters;

    @Override
    public void run() {
        for (var boosterData : boosters.values()) {
            for (var e : boosterData.getActive().entrySet()) {
                var booster = e.getValue().getFirst();
                if (!booster.isExpired()) continue;

                var uuid = e.getKey();
                boosterService.endBooster(boosterData, uuid);
                if (!boosterData.getQueue().isEmpty())
                    boosterService.startBooster(boosterData, uuid);
            }
        }
    }

}
