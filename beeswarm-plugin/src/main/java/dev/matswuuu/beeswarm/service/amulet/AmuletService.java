package dev.matswuuu.beeswarm.service.amulet;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.configuration.amulet.AmuletDefinition;
import dev.matswuuu.beeswarm.configuration.amulet.AmuletProperties;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.handler.amulet.AmuletHandler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletService {

    Cache<UUID, Amulet> unconfirmedCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();
    AmuletProperties amuletProperties;
    List<AmuletHandler> handlers;

    private AmuletDefinition getAmuletDefinition(String amuletName) {
        return amuletProperties.getAmuletMap().get(amuletName);
    }

    private AmuletDefinition getAmuletDefinition(Amulet amulet) {
        return getAmuletDefinition(amulet.getName());
    }

    public Amulet generate(User gamePlayer, String amuletName) {
        var amuletDefinition = getAmuletDefinition(amuletName);

        var totalBuffs = new HashMap<String, Float>();
        for (var generator : handlers) {
                generator.generate(gamePlayer, amuletDefinition)
                    .forEach((key, value) -> totalBuffs.merge(key, value, Float::sum));
        }

        return Amulet.builder()
                .name(amuletName)
                .stats(totalBuffs)
                .build();
    }

    public void equipAmulet(User gamePlayer, String type, Amulet amulet) {
        var oldAmulet = gamePlayer.getAmulets().put(type, amulet);
        if (oldAmulet != null) {
            new StativeUnequippedEvent(gamePlayer, amulet).callEvent();
        }

        new StativeEquippedEvent(gamePlayer, amulet).callEvent();
        I18n.sendTranslatableMessage(gamePlayer, I18N.BEESWARM_AMULET_EQUIP_AMULET, amulet.getLocalizedName());
    }

    public void giveAmulet(User gamePlayer, Amulet amulet) {
        var amuletDefinition = getAmuletDefinition(amulet);
        var type = amuletDefinition.getType();

        if (gamePlayer.getAmulets().containsKey(type)) {
            unconfirmedCache.put(gamePlayer.getId(), amulet);
            // todo: send amulet confirmation screen
        } else {
            equipAmulet(gamePlayer, type, amulet);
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
            var amuletDefinition = getAmuletDefinition(amulet);
            var type = amuletDefinition.getType();
            equipAmulet(gamePlayer, type, amulet);
        }
    }

    public void declineAmulet(User gamePlayer) {
        unconfirmedCache.invalidate(gamePlayer.getId());
    }

}
