package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.world.BeeSwarmWorld;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WorldMenuEventListener implements Listener {

    UserDataService userDataService;
    BeeSwarmWorldService beeSwarmWorldService;
    Map<String, BeeSwarmWorld> gameWorlds;

    @EventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerJoin(GamePlayerInitializeEvent<User> event) {
        var player = event.getPlayer();

        ModTransferManager.get().send("bss:change_world", player, "start");
        loadWorldMenu(player);

        var user = userDataService.getUser(player);
        beeSwarmWorldService.teleportToSpawn(user, "start");
    }

    private void loadWorldMenu(Player player) {
        var list = gameWorlds.values().stream()
                .flatMap(w -> Stream.of(w.getName(), w.getLocalizedName()))
                .toList();
        ModTransferManager.get().send("bss:load_worlds_gui", player, list);
    }

    @MessageHandler("bss:update_worlds")
    public void updateWorldMenu(@Sender Player player) {
        var user = userDataService.getUser(player);
        var amount = user.getBees().stream()
                .filter(Objects::nonNull)
                .count();

        var list = gameWorlds.values().stream()
                .flatMap(w -> Stream.of(w.getName(), amount >= w.getBeesRequired()))
                .toList();
        ModTransferManager.get().send("bss:unlock_worlds", player, list);
    }

}
