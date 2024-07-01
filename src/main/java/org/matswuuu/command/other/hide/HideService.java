package org.matswuuu.command.other.hide;

import dev.matswuuu.sprukkit.plugin.AbstractSpringPlugin;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.test.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.tide.ITideService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class HideService implements Listener {

    Map<UUID, Boolean> states = new HashMap<>();
    UserDataService userDataService;
    AbstractSpringPlugin plugin;
    ITideService tideService;

    private void hide(Player player, boolean state) {
        for (var user : userDataService.getOnlineUsers()) {
            var p = user.getPlayer();
            if (state) player.hidePlayer(plugin, p);
            else if (!tideService.isVanished(p.getUniqueId())) player.showPlayer(plugin, p);
        }
    }

    public boolean hide(Player player) {
        var uuid = player.getUniqueId();
        var state = states.containsKey(uuid) && !states.get(uuid);

        hide(player, state);

        return state;
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        for (val e : states.entrySet())
            hide(Bukkit.getPlayer(e.getKey()), e.getValue());
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getId();

        states.remove(uuid);
    }

}
