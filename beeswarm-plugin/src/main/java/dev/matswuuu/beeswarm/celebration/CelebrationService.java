package dev.matswuuu.beeswarm.celebration;

import dev.matswuuu.beeswarm.celebration.event.CelebrationEndEvent;
import dev.matswuuu.beeswarm.celebration.event.CelebrationStartEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CelebrationService {

    Set<String> activeCelebrations = new HashSet<>();
    Collection<Celebration> celebrations;

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void updateCelebrations() {
        var currentDate = LocalDate.now();
        for (var celebration : celebrations) {
            var name = celebration.getName();
            if (activeCelebrations.contains(name)) {
                if (celebration.getEndDate().isBefore(currentDate)) {
                    log.info("Celebration {} has ended", name);
                    activeCelebrations.remove(name);
                    new CelebrationEndEvent<>(celebration).callEvent();
                }
            } else {
                if (celebration.getStartDate().isBefore(currentDate)
                        && celebration.getEndDate().isAfter(currentDate)) {
                    log.info("Celebration {} has started", name);
                    activeCelebrations.add(name);
                    new CelebrationStartEvent<>(celebration).callEvent();
                }
            }
        }
    }

}
