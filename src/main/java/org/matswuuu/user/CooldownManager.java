package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.data.User;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class CooldownManager implements Manager {

    Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();

    public boolean isOnCooldown(User user, String actionId) {
        return getNext(user, actionId) > System.currentTimeMillis();
    }

    public long getNext(User user, String actionId) {
        val map = cooldowns.get(user.getId());
        return map == null ? 0L : map.getOrDefault(actionId, 0L);
    }

    public void cooldown(User user, String actionId, long cooldown, boolean shouldSave) {
        val uuid = user.getId();
        cooldowns.putIfAbsent(uuid, new HashMap<>());

        val next = System.currentTimeMillis() + cooldown;
        cooldowns.get(uuid).put(actionId, next);

        if (shouldSave) user.getCooldowns().put(actionId, next);
    }

    public void cooldown(User user, String actionId, TimeUnit timeUnit, long cooldown, boolean shouldSave) {
        cooldown(user, actionId, timeUnit.toMillis(cooldown), shouldSave);
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getId();

        cooldowns.remove(uuid);
    }

}
