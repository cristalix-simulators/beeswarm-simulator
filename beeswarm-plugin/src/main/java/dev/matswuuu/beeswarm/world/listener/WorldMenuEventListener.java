package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorld;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.google.common.collect.CollectSpliterators.flatMap;

@Component

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WorldMenuEventListener implements Listener {
    BeeSwarmWorldService beeSwarmWorldService;
    Map<String, BeeSwarmWorld> gameWorlds;

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerJoin(GamePlayerInitializeEvent<User> event) {
        var player = event.getPlayer();

        ModTransferManager.get().send("bss:change_world", player, "start");
        loadWorldMenu(player);
        beeSwarmWorldService.teleportToSpawn(UserUtil.getUser(player), "start");
    }

    private void loadWorldMenu(Player player) {
        var map = gameWorlds.values().stream()
                .collect(Collectors.toMap(BeeSwarmWorld::getName, BeeSwarmWorld::getLocalizedName));
        ModTransferManager.get().send("bss:load_worlds_gui", player, map);
    }

    @MessageHandler("bss:update_worlds")
    public void updateWorldMenu(@Sender User user) {
        var amount = user.getBees().stream()
                .filter(Objects::nonNull)
                .count();

        var list = gameWorlds.values().stream()
                .flatMap(w -> Stream.of(w.getName(), amount >= w.getBeesRequired()))
                .toList();
        ModTransferManager.get().send("bss:unlock_worlds", user, list);
    }

}
