package dev.matswuuu.beeswarm.hive.bee.ability.mark;

import dev.matswuuu.beeswarm.bee.ability.listener.mark.GamePlayerCollectMarkTokenListener;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.scheduler.Scheduler;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.zone.data.Zone;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MarkUpdaterTask {

    Map<UUID, Map<Zone, Double>> active;
    Wada wada;

    @Autowired
    public MarkUpdaterTask(GamePlayerCollectMarkTokenListener markManager, Wada wada) {
        this.active = markManager.getActive();
        this.wada = wada;
    }

    @BukkitSync
    @Scheduled(fixedRate = 10)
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
                zoneManager.remove(entry.getKey());
            }

            if (map.isEmpty()) iterator.remove();
        }
    }

}
