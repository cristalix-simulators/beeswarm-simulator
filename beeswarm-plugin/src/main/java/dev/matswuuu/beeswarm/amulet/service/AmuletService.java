package dev.matswuuu.beeswarm.amulet.service;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.amulet.configuration.AmuletProperties;
import dev.matswuuu.beeswarm.amulet.data.Amulet;
import dev.matswuuu.beeswarm.event.amulet.AmuletGeneratedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.amulet.handler.AmuletHandler;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.I18n;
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
            .build();

    StatService statService;
    AmuletProperties amuletProperties;
    List<AmuletHandler> handlers;

    public Map<String, AmuletDefinition> getAmuletDefinitionMap() {
        return amuletProperties.getAmuletMap();
    }

    public AmuletDefinition getAmuletDefinition(String amuletName) {
        return amuletProperties.getAmuletMap().get(amuletName);
    }

    public Amulet generate(User gamePlayer, String amuletName) {
        var amuletDefinition = getAmuletDefinition(amuletName);

        var totalBuffs = new HashMap<String, Float>();
        for (var generator : handlers) {
                generator.generate(gamePlayer, amuletDefinition)
                    .forEach((key, value) -> totalBuffs.merge(key, value, Float::sum));
        }

        return Amulet.builder()
                .type(amuletDefinition.getType())
                .name(amuletName)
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

            new StativeUnequippedEvent(gamePlayer, oldAmulet).callEvent();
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
            I18n.sendTranslatableMessage(gamePlayer, I18N.BEESWARM_AMULET_EQUIP_AMULET, amulet.getLocalizedName());
            equipAmulet(gamePlayer, amulet, true);
        }
    }

    public void giveAmulet(User gamePlayer, String amuletName) {
        var amulet = generate(gamePlayer, amuletName);
        giveAmulet(gamePlayer, amulet);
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

}
