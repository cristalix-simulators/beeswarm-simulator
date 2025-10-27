package dev.matswuuu.beeswarm.field.scheduled;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldBlockUpdateScheduled {

    FieldService fieldService;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        var current = System.currentTimeMillis();
        for (var flowerBlock : fieldService.getFlowerBlocks()) {
            var next = flowerBlock.getNextIncrease();
            if (next != -1 && current >= next) {
                flowerBlock.increase();
            }
        }
    }

}
