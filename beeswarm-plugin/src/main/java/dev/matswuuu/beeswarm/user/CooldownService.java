package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CooldownService implements Listener {

    Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();
    UserDataService userDataService;

    public long getNext(UUID uuid, String actionId) {
        var map = cooldowns.get(uuid);
        return map == null ? 0L : map.getOrDefault(actionId, 0L);
    }

    public boolean isOnCooldown(UUID uuid, String actionId) {
        return getNext(uuid, actionId) > System.currentTimeMillis();
    }

    public boolean isOnCooldown(User user, String actionId) {
        return isOnCooldown(user.getId(), actionId);
    }

    public boolean isOnCooldown(Player player, String actionId) {
        return isOnCooldown(player.getUniqueId(), actionId);
    }

    public void cooldown(User user, String actionId, long cooldown, boolean shouldSave) {
        var uuid = user.getId();
        cooldowns.putIfAbsent(uuid, new HashMap<>());

        var next = System.currentTimeMillis() + cooldown;
        cooldowns.get(uuid).put(actionId, next);

        if (shouldSave) user.getCooldownMap().put(actionId, next);
    }

    public void cooldown(UUID uuid, String actionId, long cooldown, boolean shouldSave) {
        cooldown(userDataService.getUser(uuid), actionId, cooldown, shouldSave);
    }

    public void cooldown(Player player, String actionId, long cooldown, boolean shouldSave) {
        cooldown(userDataService.getUser(player), actionId, cooldown, shouldSave);
    }

    public void cooldown(User user, String actionId, TimeUnit timeUnit, long cooldown, boolean shouldSave) {
        cooldown(user, actionId, timeUnit.toMillis(cooldown), shouldSave);
    }

    @EventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        cooldowns.remove(user.getId());
    }

}
