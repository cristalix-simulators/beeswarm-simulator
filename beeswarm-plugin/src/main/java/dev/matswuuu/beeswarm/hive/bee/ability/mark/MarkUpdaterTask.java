package dev.matswuuu.beeswarm.hive.bee.ability.mark;

import dev.matswuuu.beeswarm.bee.ability.listener.mark.GamePlayerCollectMarkTokenListener;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.IQuadZone;

import java.util.Map;
import java.util.UUID;

@Scheduler
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MarkUpdaterTask implements Runnable {

    Map<UUID, Map<IQuadZone, Double>> active;
    Wada wada;

    @Autowired
    public MarkUpdaterTask(GamePlayerCollectMarkTokenListener markManager, Wada wada) {
        this.active = markManager.getActive();
        this.wada = wada;
    }

    @Override
    public void run() {
        var zoneManager = wada.getZoneManager();
        var current = System.currentTimeMillis();

        var iterator = active.entrySet().iterator();
        while (iterator.hasNext()) {
            var map = iterator.next().getValue();
            var iterator1 = map.entrySet().iterator();

            while (iterator1.hasNext()) {
                var entry = iterator1.next();
                if (entry.getValue() > current) continue;

                iterator1.remove();
                zoneManager.removeZone(entry.getKey());
            }

            if (map.isEmpty()) iterator.remove();
        }
    }

}
