package dev.matswuuu.beeswarm.bee.ability.listener.mark;

import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.bee.service.BeeService;
import dev.matswuuu.beeswarm.hive.bee.ability.mark.Mark;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.IQuadZone;
import ru.cristalix.wada.module.zone.QuadZone;
import ru.cristalix.wada.util.Color;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectMarkTokenListener {

    Map<UUID, Map<IQuadZone, Double>> active = new HashMap<>();

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Mark> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var loc = event.getFlowerBlock().getLocation();
        var duration = token.getDuration();
        var zone = Wada.get().getZoneManager().zoneBuilder()
                .location(loc)
                .whoCanView(user.getPlayer())
                .color(Color.WHITE)
                .size(4.5)
                .onCollisionStateChange((player, state) -> {
                    if (!player.getUniqueId().equals(user.getId())) return;

                    if (state) {
                        new EffectStartEvent<>(user, token).callEvent();
                    } else {
                        new EffectEndEvent<>(user, token).callEvent();
                    }
                })
                .build();
        Wada.get().getZoneManager().addZone(zone);

        var uuid = user.getId();
        active.putIfAbsent(uuid, new HashMap<>());
        active.computeIfPresent(uuid, (_, v) -> {
            v.put(zone, System.currentTimeMillis() + duration * 1_000);
            return v;
        });
    }

    @GenericEventHandler
    public void onUserQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        var uuid = user.getId();
        if (!active.containsKey(uuid)) return;

        var zoneManager = Wada.get().getZoneManager();
        for (var k : active.get(uuid).keySet())
            zoneManager.removeZone(k);

        active.remove(uuid);
    }

}
