package org.matswuuu.user.test;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.diamondden.api.AsyncPlayerJoinEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import ru.cristalix.core.data.PlayerDataService;
import ru.cristalix.core.data.listener.PlayerChangeConnectionStateListener;

import java.time.Duration;
import java.time.Instant;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerDataListener implements Listener {

    UserDataService userDataService;

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        var player = event.getPlayer();
        var uuid = player.getUniqueId();

        userDataService.findById(uuid)
                .thenAccept(user -> {
                    var timeout = user.getTimeout();
                    if (timeout > 0 && timeout > Instant.now().toEpochMilli() - 5_000)
                        throw new RuntimeException("Player " + user + " data was not loaded");
                    else event.allow();
                })
                .exceptionally(e -> {
                    player.sendMessage(new TranslatableComponent("beeswarm.data.notloaded"));
                    event.disconnect("");

                    log.warn("Could not load data for {}({})", player.getName(), uuid, e);
                    return null;
                });
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var user = userDataService.getUser(player);
        player.setBungeePlayer(user);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        var player = event.getPlayer();
        var user = userDataService.getUser(player);
        user.setTimeout(0);

        userDataService.save(user);
    }

}
