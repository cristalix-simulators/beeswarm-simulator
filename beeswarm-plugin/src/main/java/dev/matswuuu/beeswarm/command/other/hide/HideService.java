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

    GamePlayerService gamePlayerService;
    AbstractSpringPlugin plugin;
    ITideService tideService;

    public void hide(Player player, boolean hidden) {
        for (var p : gamePlayerService.getOnlinePlayers()) {
            if (hidden && !tideService.isVanished(p.getUniqueId()))
                player.hidePlayer(plugin, p);
            else player.showPlayer(plugin, p);
        }
    }

}
