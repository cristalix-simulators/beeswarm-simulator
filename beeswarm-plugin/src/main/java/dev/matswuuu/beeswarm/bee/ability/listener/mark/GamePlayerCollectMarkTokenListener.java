package dev.matswuuu.beeswarm.bee.ability.listener.mark;

import dev.matswuuu.beeswarm.effect.EffectService;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.mark.Mark;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.common.world.collision.data.CollisionState;
import gg.cristalix.wada.component.zone.data.Zone;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectMarkTokenListener {

    Map<UUID, Map<Zone, Double>> active = new HashMap<>();
    EffectService effectService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Mark> event) {
        var gamePlayer = event.getGamePlayer();
        var token = event.getToken();
        var loc = event.getFlowerBlock().getLocation();
        var duration = token.getDuration();

        var zone = Zone.builder()
                .location(loc)
                .whoCanView(gamePlayer.getPlayer())
                .color(Palette.WHITE)
                .size(4.5)
                .onPlayerCollision((player, state, _) -> {
                    if (!player.getUniqueId().equals(gamePlayer.getId())) return;

                    if (state == CollisionState.JOIN) {
                        new EffectStartEvent<>(gamePlayer, token).callEvent();
                    } else {
                        effectService.removeEffect(gamePlayer, token.getContainer());
                    }
                })
                .build();
        Wada.get().getZoneManager().add(zone);

        var uuid = gamePlayer.getId();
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
            zoneManager.remove(k);

        active.remove(uuid);
    }

}
