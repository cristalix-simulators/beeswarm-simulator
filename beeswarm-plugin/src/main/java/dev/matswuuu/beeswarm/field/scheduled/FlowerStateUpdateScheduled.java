package dev.matswuuu.beeswarm.field.scheduled;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerStateHandler;
import dev.matswuuu.beeswarm.field.flower.data.FlowerStateData;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@SuppressWarnings({"unchecked", "rawtypes"})
public class FlowerStateUpdateScheduled {

    Map<Class<? extends FlowerStateData>, FlowerStateHandler> handlerMap = new HashMap<>();
    FieldService fieldService;

    public FlowerStateUpdateScheduled(Set<FlowerStateHandler> handlers, FieldService fieldService) {
        for (var handler : handlers) {
            handlerMap.put(handler.getTargetClass(), handler);
        }
        this.fieldService = fieldService;
    }

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        var flowerBlocks = fieldService.getFlowerBlocks();
        for (var flowerBlock : flowerBlocks) {
            var iterator = flowerBlock.getStateMap().values().iterator();
            while (iterator.hasNext()) {
                var stateData = iterator.next();
                if (!stateData.isExpired()) continue;

                iterator.remove();

                var handler = handlerMap.get(stateData.getClass());
                if (handler == null) {
                    log.error("No handler for flower state '{}'", stateData.getClass());
                } else {
                    handler.removeState(flowerBlock, stateData);
                }
            }
        }
    }

}
