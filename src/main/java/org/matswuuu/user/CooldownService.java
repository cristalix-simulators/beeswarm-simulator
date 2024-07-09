package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class CooldownService implements Listener {

    Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();

    public boolean isOnCooldown(User user, String actionId) {
        return getNext(user, actionId) > System.currentTimeMillis();
    }

    public long getNext(User user, String actionId) {
        var map = cooldowns.get(user.getId());
        return map == null ? 0L : map.getOrDefault(actionId, 0L);
    }

    public void cooldown(User user, String actionId, long cooldown, boolean shouldSave) {
        var uuid = user.getId();
        cooldowns.putIfAbsent(uuid, new HashMap<>());

        var next = System.currentTimeMillis() + cooldown;
        cooldowns.get(uuid).put(actionId, next);

        if (shouldSave) user.getCooldowns().put(actionId, next);
    }

    public void cooldown(User user, String actionId, TimeUnit timeUnit, long cooldown, boolean shouldSave) {
        cooldown(user, actionId, timeUnit.toMillis(cooldown), shouldSave);
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        var user = event.getUser();
        var uuid = user.getId();

        cooldowns.remove(uuid);
    }

}
