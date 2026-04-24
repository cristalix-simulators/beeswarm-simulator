package dev.matswuuu.beeswarm.command.other.hide;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Service;
import ru.cristalix.core.spectate.ISpectateService;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HideService {

    Set<UUID> hidden = new HashSet<>();
    GamePlayerService gamePlayerService;
    AbstractSpringPlugin plugin;
    ISpectateService spectateService;

    public void hide(Player player, boolean hidden) {
        var playerId = player.getUniqueId();
        if (hidden) {
            this.hidden.add(playerId);
        } else {
            this.hidden.remove(playerId);
        }

        for (var p : gamePlayerService.getOnlinePlayers()) {
            if (hidden) {
                player.hidePlayer(plugin, p);
            } else if (!spectateService.isSpectating(p.getUniqueId())) {
                player.showPlayer(plugin, p);
            }
        }
    }

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        for (var uuid : hidden) {
            var hiddenPlayer = Bukkit.getPlayer(uuid);
            if (hiddenPlayer != null) {
                hiddenPlayer.hidePlayer(plugin, player);
            }
        }
    }

    @GenericEventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        hidden.remove(event.getPlayer().getUniqueId());
    }

}
