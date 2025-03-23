package dev.matswuuu.beeswarm.field.scheduled;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldBlockUpdateScheduled {

    Map<String, Field> fields;

    @BukkitSync
    @Scheduled(fixedRate = 3, timeUnit = TimeUnit.SECONDS)
    public void update() {
        for (var field : fields.values())
            for (var fb : field.getArea())
                fb.increase();
    }

}
