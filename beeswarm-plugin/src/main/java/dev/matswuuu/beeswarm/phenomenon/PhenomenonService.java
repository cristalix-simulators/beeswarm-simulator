package dev.matswuuu.beeswarm.phenomenon;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.phenomenon.configuration.PhenomenonConfiguration;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import gg.cristalix.wada.color.palette.Palette;
import io.prometheus.metrics.config.ExporterPushgatewayProperties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.cristalix.paper.ChunkUtil;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PhenomenonService {

    Map<String, PhenomenonHandler> handlerMap = new HashMap<>();
    PhenomenonConfiguration phenomenonConfiguration;

    @NonFinal
    long next;

    public PhenomenonService(Set<PhenomenonHandler> handlers,
                             PhenomenonConfiguration phenomenonConfiguration) {
        this.phenomenonConfiguration = phenomenonConfiguration;
        for (var handler : handlers) {
            handlerMap.put(handler.getId(), handler);
        }
    }

    private PhenomenonHandler getHandler(String phenomenonId) {
        var handler = handlerMap.get(phenomenonId);
        if (handler == null) {
            throw new IllegalArgumentException("Phenomenon not found: %s".formatted(phenomenonId));
        }
        return handler;
    }

    @BukkitSync
    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void update() {
        var running = false;
        var current = System.currentTimeMillis();
        for (var handler : handlerMap.values()) {
            var finishTime = handler.getFinishTime();
            if (finishTime == 0) continue;

            if (current >= finishTime) {
                stop(handler.getId(), true);
            } else {
                running = true;
            }
        }

        if (!running && current >= next) {
            next = current + phenomenonConfiguration.getPeriod().toMillis();
            var phenomenonId = phenomenonConfiguration.getProbabilityMap().get();
            start(phenomenonId);
        }
    }

    public void start(String phenomenonId) {
        var handler = getHandler(phenomenonId);
        for (var conflictingPhenomenon : handler.getConflictingPhenomenons()) {
            stop(conflictingPhenomenon, false);
        }

        log.info("Starting phenomenon: {}", phenomenonId);

        handler.start();
        MessageUtil.sendAll(Palette.GREEN_LIGHT, true,
                I18N.BEESWARM_PHENOMENON_STARTED, I18NPattern.PHENOMENON_NAME.apply(phenomenonId));
    }

    public void stop(String phenomenonId, boolean force) {
        var handler = getHandler(phenomenonId);
        if (!handler.isActive() && !force) return;

        log.info("Stopping phenomenon: {}", phenomenonId);

        handler.stop();
        MessageUtil.sendAll(Palette.GREEN_LIGHT, true,
                I18N.BEESWARM_PHENOMENON_FINISHED, I18NPattern.PHENOMENON_NAME.apply(phenomenonId));
    }

}
