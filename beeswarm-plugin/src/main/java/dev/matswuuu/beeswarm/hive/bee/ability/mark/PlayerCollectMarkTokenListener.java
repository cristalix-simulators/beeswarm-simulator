package dev.matswuuu.beeswarm.hive.bee.ability.mark;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.IQuadZone;
import ru.cristalix.wada.module.zone.QuadZone;
import ru.cristalix.wada.util.Color;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerCollectMarkTokenListener implements Listener {

    @Getter
    Map<UUID, Map<IQuadZone, Double>> active = new HashMap<>();
    UserRepository userRepository;
    BeeService beeService;
    Wada wada;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<Mark> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var loc = event.getFlowerBlock().getBlock().getLocation().clone().add(0, 1, 0);
        var zone = QuadZone.builder()
                .location(loc)
                .whoCanView(user.getPlayer())
                .color(Color.WHITE)
                .size(4.5)
                .onCollisionStateChange((_, state) ->
                        userRepository.changeStats(user, Stats.POLLEN, state ? 0.5 : -0.5))
                .build();
        wada.getZoneManager().addZone(zone);

        var duration = token.getDuration() + beeService.getAverage(user) * 0.1;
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

        var zoneManager = wada.getZoneManager();
        for (var k : active.get(uuid).keySet())
            zoneManager.removeZone(k);

        active.remove(uuid);
    }

}
