package dev.matswuuu.beeswarm.command.other.hide;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.bootstarter.plugin.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.tide.ITideService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HideService {

    Map<UUID, Boolean> states = new HashMap<>();
    GamePlayerService gamePlayerService;
    AbstractSpringPlugin plugin;
    ITideService tideService;

    private void hide(Player player, boolean hidden) {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var p = user.getPlayer();
            if (hidden && !tideService.isVanished(p.getUniqueId())) player.showPlayer(plugin, p);
            else player.hidePlayer(plugin, p);
        }
    }

    public boolean hide(Player player) {
        var uuid = player.getUniqueId();
        var hidden = !states.containsKey(uuid) && !states.get(uuid);

        hide(player, hidden);
        states.put(uuid, hidden);

        return hidden;
    }

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        for (var e : states.entrySet())
            hide(Bukkit.getPlayer(e.getKey()), e.getValue());
    }

    @GenericEventHandler
    public void onUserQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        states.remove(user.getId());
    }

}
