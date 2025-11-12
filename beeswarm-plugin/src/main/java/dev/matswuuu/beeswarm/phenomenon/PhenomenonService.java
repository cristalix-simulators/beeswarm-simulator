package dev.matswuuu.beeswarm.phenomenon;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.phenomenon.PhenomenonRemovePayload;
import dev.matswuuu.beeswarm.payload.phenomenon.PhenomenonStartPayload;
import dev.matswuuu.beeswarm.phenomenon.configuration.PhenomenonConfiguration;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PhenomenonService {

    @Getter
    Map<String, PhenomenonData> activePhenomenons = new HashMap<>();

    Map<String, PhenomenonHandler> handlerMap = new HashMap<>();
    MessageService messageService;
    PhenomenonConfiguration phenomenonConfiguration;

    @NonFinal
    long next;

    public PhenomenonService(Set<PhenomenonHandler> handlers,
                             MessageService messageService,
                             PhenomenonConfiguration phenomenonConfiguration) {
        this.messageService = messageService;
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

    public void sendPhenomenon(PhenomenonData phenomenonData, Collection<? extends Player> players) {
        var phenomenonId = phenomenonData.id();
        var localizedName = I18NPattern.PHENOMENON_NAME.formatted(phenomenonId);
        var texture = I18NPattern.PHENOMENON_TEXTURE.formatted(phenomenonId);
        var description = I18NPattern.PHENOMENON_DESCRIPTION.formatted(phenomenonId);
        var startTime = phenomenonData.startTime();
        var endTime = phenomenonData.finishTime();

        var payload = new PhenomenonStartPayload(
                phenomenonId, localizedName, texture, description, startTime, endTime);
        messageService.send(players, MessageChannel.PHENOMENON_START, payload, JsonMessageSerializer.class);
    }

    public void removePhenomenon(String phenomenonId, Collection<? extends Player> players) {
        var payload = new PhenomenonRemovePayload(phenomenonId);
        messageService.send(players, MessageChannel.PHENOMENON_REMOVE, payload, JsonMessageSerializer.class);
    }

    public void start(String phenomenonId) {
        var handler = getHandler(phenomenonId);
        var phenomenon = handler.getPhenomenon();
        for (var conflictingPhenomenon : phenomenon.getConflictingPhenomenons()) {
            stop(conflictingPhenomenon, false);
        }

        log.info("Starting phenomenon: {}", phenomenonId);

        handler.start();
        MessageUtil.sendAll(Palette.GREEN_LIGHT, true,
                I18N.BEESWARM_PHENOMENON_STARTED, I18NPattern.PHENOMENON_NAME.formatted(phenomenonId));

        var startTime = System.currentTimeMillis();
        var finishTime = handler.getFinishTime();
        var phenomenonData = new PhenomenonData(phenomenonId, startTime, finishTime);
        activePhenomenons.put(phenomenonId, phenomenonData);
        sendPhenomenon(phenomenonData, Bukkit.getOnlinePlayers());
    }

    public void stop(String phenomenonId, boolean force) {
        var handler = getHandler(phenomenonId);
        if (!handler.isActive() && !force) return;

        log.info("Stopping phenomenon: {}", phenomenonId);

        handler.stop();
        MessageUtil.sendAll(Palette.GREEN_LIGHT, true,
                I18N.BEESWARM_PHENOMENON_FINISHED, I18NPattern.PHENOMENON_NAME.formatted(phenomenonId));

        activePhenomenons.remove(phenomenonId);
        removePhenomenon(phenomenonId, Bukkit.getOnlinePlayers());
    }

}
