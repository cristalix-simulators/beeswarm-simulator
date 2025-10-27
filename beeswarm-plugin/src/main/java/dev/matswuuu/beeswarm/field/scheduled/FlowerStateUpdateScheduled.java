package dev.matswuuu.beeswarm.field.scheduled;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerStateHandler;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings({"unchecked", "rawtypes"})
public class FlowerStateUpdateScheduled {

    Set<FlowerStateHandler> handlers;
    FieldService fieldService;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        var flowerBlocks = fieldService.getFlowerBlocks();
        for (var flowerBlock : flowerBlocks) {
            if (!flowerBlock.isShouldUpdate()) continue;

            flowerBlock.getStateMap().values().removeIf(stateData -> {
                if (!stateData.isExpired()) return false;

                for (var handler : handlers) {
                    if (handler.supports(stateData)) {
                        handler.removeState(flowerBlock, stateData);
                    }
                }
                return true;
            });
        }
    }

}
