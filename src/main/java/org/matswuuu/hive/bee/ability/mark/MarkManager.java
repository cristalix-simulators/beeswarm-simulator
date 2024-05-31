package org.matswuuu.hive.bee.ability.mark;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.annotations.GsonSerializer;
import org.matswuuu.utils.annotations.JsonCache;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.zone.IQuadZone;
import ru.cristalix.wada.module.zone.QuadZone;
import ru.cristalix.wada.util.Color;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RepeatingTask(period = 20)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class MarkManager extends BukkitRunnable implements Manager, JsonDeserializer<Mark> {

    Map<UUID, Map<IQuadZone, Double>> active = new HashMap<>();
    UserRepository userRepository;
    BeeManager beeManager;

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

            if (map.isEmpty()) iterator.remove();
        }
    }

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Mark mark)) return;

        val user = event.getUser();
        val loc = event.getFlowerBlock().getBlock().getLocation().clone().add(0, 1, 0);
        val zone = QuadZone.builder()
                .location(loc)
                .whoCanView(user.getPlayer())
                .color(Color.WHITE)
                .size(4.5)
                .onCollisionStateChange((_, state) ->
                        userRepository.changeStats(user, Stats.POLLEN, state ? 0.5 : -0.5))
                .build();
        Wada.get().getZoneManager().addZone(zone);

        val duration = mark.getDuration() + beeManager.getAverage(user) * 0.1;
        val uuid = user.getUuid();
        active.putIfAbsent(uuid, new HashMap<>());
        active.computeIfPresent(uuid, (_, v) -> {
            v.put(zone, System.currentTimeMillis() + duration * 1_000);
            return v;
        });
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getUuid();
        if (!active.containsKey(uuid)) return;

        val zoneManager = Wada.get().getZoneManager();
        for (val k : active.get(uuid).keySet())
            zoneManager.removeZone(k);

        active.remove(uuid);
    }

    @Override
    public Mark deserialize(JsonElement json, Type type,
                            JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = I18n.of(jsonObject.get("description").getAsString(), "50%");
        val duration = jsonObject.get("duration").getAsDouble();

        return new Mark(name, localizedName, description, duration);
    }

}
