package org.matswuuu.user.mongo;

import dev.matswuuu.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.diamondden.api.AsyncPlayerJoinEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.CraftServer;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.data.PlayerDataService;
import ru.cristalix.core.data.event.PlayerDataLoadEvent;

import java.time.Duration;
import java.util.Iterator;
import java.util.function.Consumer;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerDataListener implements Listener {

    private static final long DEFAULT_TIMEOUT = Duration.ofMinutes(5).toMillis();

    UserDataService userDataService;
    SchedulerService schedulerService;

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        var player = event.getPlayer();
        var uuid = player.getUniqueId();

        userDataService.findById(uuid)
                .thenAccept(user -> MinecraftServer.SERVER.postToMainThread(() -> {
                    if (((CraftPlayer) player).getHandle().playerConnection.isDisconnected()) return;

                    var u = user;
                    if (user == null) {
                        u = new User(uuid);
                        userDataService.addUser(u);
                        event.allow();

                        new GamePlayerCreateEvent<>(u).callEvent();
                    } else {
                        var timeout = u.getTimeout();
                        if (timeout > 0 && timeout > System.currentTimeMillis() - DEFAULT_TIMEOUT)
                            throw new RuntimeException("Player " + u.getId() + " data was not loaded");

                        userDataService.addUser(u);
                        event.allow();
                    }
                }))
                .exceptionally(e -> {
                    player.sendMessage(new TranslatableComponent("beeswarm.data.notloaded"));
                    event.disconnect("");

                    log.warn("Could not load data for {}({})", player.getName(), uuid, e);
                    return null;
                });
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var user = userDataService.getUser(player);

        try {
            user.setTimeout(System.currentTimeMillis());
            userDataService.save(user);
        } catch (Exception e) {
            player.sendMessage(new TranslatableComponent("beeswarm.data.notloaded"));
            player.kickPlayer(e.getMessage());
        }

        new GamePlayerInitializeEvent<>(user).callEvent();
    }

    @SneakyThrows
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        var player = event.getPlayer();
        var user = userDataService.getUser(player);
        if (user == null) return;

        new GamePlayerQuitEvent<>(user).callEvent();

        user.setTimeout(0);
        userDataService.save(user);
        userDataService.removeUser(user);
    }

}