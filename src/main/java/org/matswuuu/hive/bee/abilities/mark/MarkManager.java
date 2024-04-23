package org.matswuuu.hive.bee.abilities.mark;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.events.token.PlayerCollectTokenEvent;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.IQuadZone;
import ru.cristalix.wada.util.Color;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MarkManager implements Listener {

    Map<UUID, Map<IQuadZone, Double>> active = new HashMap<>();
    BeeManager beeManager;

    @EventHandler
    public void onPlayerCollectToken(PlayerCollectTokenEvent event) {
        if (!(event.getToken() instanceof Mark mark)) return;

        val player = event.getPlayer();
        val loc = event.getFlowerBlock().getBlock().getLocation();

        val zoneManager = Wada.get().getZoneManager();
        val zone = zoneManager.zoneBuilder()
                .location(loc)
                .whoCanView(player)
                .color(Color.WHITE)
                .size(3.5)
                .onCollisionStateChange((p, state) -> {
                    User user = p.getBungeePlayer();
                    user.changeStats(Stats.POLLEN, state ? 0.5 : -0.5);
                })
                .build();

        zoneManager.addZone(zone);

        val duration = mark.getDuration() + beeManager.getAverage(player) * 0.1;
        val uuid = player.getUniqueId();
        active.computeIfAbsent(uuid, _ -> new HashMap<>());
        active.computeIfPresent(uuid, (_, v) -> {
            v.put(zone, System.currentTimeMillis() + duration * 1_000);
            return v;
        });
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        val uuid = player.getUniqueId();
        if (!active.containsKey(uuid)) return;

        val zoneManager = Wada.get().getZoneManager();
        for (val k : active.get(uuid).keySet())
            zoneManager.removeZone(k);

        active.remove(uuid);
    }

    @RepeatingTask(period = 20)
    public class Timer extends BukkitRunnable {

        @Override
        public void run() {
            val zoneManager = Wada.get().getZoneManager();
            val current = System.currentTimeMillis();

            val iterator = active.entrySet().iterator();
            while (iterator.hasNext()) {
                val map = iterator.next().getValue();
                val iterator1 = map.entrySet().iterator();

                while (iterator1.hasNext()) {
                    val entry = iterator1.next();
                    if (entry.getValue() > current) continue;

                    iterator1.remove();
                    zoneManager.removeZone(entry.getKey());
                }

                if (map.isEmpty())
                    iterator.remove();
            }
        }
    }

}
