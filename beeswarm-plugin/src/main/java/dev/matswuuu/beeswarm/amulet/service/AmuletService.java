package dev.matswuuu.beeswarm.amulet.service;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalCause;
import com.google.common.cache.RemovalListener;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletProperties;
import dev.matswuuu.beeswarm.amulet.data.Amulet;
import dev.matswuuu.beeswarm.amulet.handler.AmuletHandler;
import dev.matswuuu.beeswarm.amulet.handler.DefaultAmuletHandler;
import dev.matswuuu.beeswarm.amulet.handler.stat.AmuletStatHandler;
import dev.matswuuu.beeswarm.event.amulet.AmuletGeneratedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@EnableConfigurationProperties(AmuletProperties.class)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletService {

    Cache<UUID, Amulet> unconfirmedCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .removalListener((RemovalListener<UUID, Amulet>) notification -> {
                if (notification.getCause() != RemovalCause.EXPIRED) return;
                var gamePlayer = GamePlayerUtil.getGamePlayer(notification.getKey());
                gamePlayer.getAmulets().addLastAmulet(notification.getValue());
            })
            .build();

    StatService statService;
    AmuletProperties amuletProperties;
    List<AmuletHandler> handlers;
    List<AmuletStatHandler> statHandlers;

    public Map<String, AmuletDefinition> getAmuletDefinitionMap() {
        return amuletProperties.getAmuletMap();
    }

    public AmuletDefinition getAmuletDefinition(String amuletName) {
        return amuletProperties.getAmuletMap().get(amuletName);
    }

    public Amulet generate(User gamePlayer, Map<String, Double> amulets) {
        var definitionMap = new HashMap<AmuletDefinition, Double>();
        for (var e : amulets.entrySet()) {
            var definition = getAmuletDefinition(e.getKey());
            var probability = e.getValue();
            definitionMap.put(definition, probability);
        }

        var amuletDefinition = handlers.stream()
                .filter(handler -> handler.match(definitionMap))
                .map(handler -> handler.getRandom(gamePlayer, definitionMap))
                .findFirst()
                .orElse(new DefaultAmuletHandler().getRandom(gamePlayer, definitionMap));

        var totalBuffs = new HashMap<String, Float>();
        for (var generator : statHandlers) {
                generator.generate(gamePlayer, amuletDefinition)
                    .forEach((key, value) -> totalBuffs.merge(key, value, Float::sum));
        }

        return Amulet.builder()
                .type(amuletDefinition.getType())
                .name(amuletDefinition.getName())
                .stats(totalBuffs)
                .receivedTime(System.currentTimeMillis())
                .build();
    }

    public void equipAmulet(User gamePlayer, Amulet amulet, boolean history) {
        var amuletMap = gamePlayer.getAmulets();
        var oldAmulet = amuletMap.put(amulet.getType(), amulet);

        if (oldAmulet != null) {
            if (history) {
                amuletMap.addLastAmulet(oldAmulet);
            }

            new StativeUnequippedEvent<>(gamePlayer, oldAmulet).callEvent();
        }

        new StativeEquippedEvent<>(gamePlayer, amulet).callEvent();
        ModTransferManager.get().send(MessageChannel.AMULET_EQUIP, gamePlayer, amulet);
    }

    public void giveAmulet(User gamePlayer, Amulet amulet) {
        new AmuletGeneratedEvent(gamePlayer, amulet).callEvent();

        var amuletMap = gamePlayer.getAmulets();
        var type = amulet.getType();

        if (amuletMap.containsKey(type)) {
            var lastAmulet = amuletMap.get(type);
            unconfirmedCache.put(gamePlayer.getId(), amulet);
            ModTransferManager.get().send(MessageChannel.AMULET_CONFIRMATION_SCREEN_OPEN, gamePlayer,
                    lastAmulet.getName(),
                    statService.getStats(lastAmulet.getStats()),
                    amulet.getName(),
                    statService.getStats(amulet.getStats())
            );
        } else {
            MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT,
                    I18N.BEESWARM_AMULET_EQUIP_AMULET, amulet.getLocalizedName());
            equipAmulet(gamePlayer, amulet, true);
        }
    }

    public Amulet giveAmulet(User gamePlayer, Map<String, Double> amulets) {
        var amulet = generate(gamePlayer, amulets);
        giveAmulet(gamePlayer, amulet);
        return amulet;
    }

    public void confirmAmulet(User gamePlayer) {
        var playerId = gamePlayer.getId();
        var amulet = unconfirmedCache.getIfPresent(playerId);
        if (amulet != null) {
            unconfirmedCache.invalidate(playerId);
            equipAmulet(gamePlayer, amulet, true);
        }
    }

    public void declineAmulet(User gamePlayer) {
        var playerId = gamePlayer.getId();
        var amulet = unconfirmedCache.getIfPresent(playerId);
        if (amulet != null) {
            unconfirmedCache.invalidate(playerId);
            gamePlayer.getAmulets().addLastAmulet(amulet);
        }
    }

    private Map<String, AmuletDefinition.Buff> getStatsRangeMap(AmuletDefinition definition) {
        var buffs = definition.getBuffs();

        var minStats = new HashMap<String, AmuletDefinition.Buff>();
        for (var buff : buffs) {
            minStats.put(buff.getName(), buff);
        }
        return minStats;
    }

    public void normalizeAmulets(User gamePlayer) {
        var amulets = gamePlayer.getAmulets().values();
        for (var amulet : amulets) {
            var definition = getAmuletDefinition(amulet.getName());
            var rangeMap = getStatsRangeMap(definition);
            amulet.getOriginalStats().replaceAll((k, v) -> {
                var buff = rangeMap.get(k);
                if (buff == null) return v; // In case with moon amulet (CAPACITY)
                return Math.max(buff.getMin(), Math.min(buff.getMax(), v));
            });
        }
    }

}
