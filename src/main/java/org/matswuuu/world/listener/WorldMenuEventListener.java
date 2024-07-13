package org.matswuuu.world.listener;

import dev.matswuuu.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.world.BeeSwarmWorld;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

@Component

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WorldMenuEventListener implements Listener, MessageListener {

    UserDataService userDataService;
    BeeSwarmWorldService beeSwarmWorldService;
    Map<String, BeeSwarmWorld> gameWorlds;

    @EventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerJoin(GamePlayerInitializeEvent<User> event) {
        var player = event.getPlayer();

        new AdvancedModTransfer()
                .writeString("start")
                .send("bss:change_world", player);

        loadWorldMenu(player);

        var user = userDataService.getUser(player);
        beeSwarmWorldService.teleportToSpawn(user, "start");
    }

    private void loadWorldMenu(Player player) {
        var outData = new AdvancedModTransfer();

        for (var w : gameWorlds.values())
            outData.writeString(w.getName())
                    .writeString(w.getLocalizedName());

        outData.send("bss:load_worlds_gui", player);
    }

    @MessageHandler(channel = "bss:update_worlds")
    public void updateWorldMenu(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var amount = user.getBees().stream()
                .filter(Objects::nonNull)
                .count();

        var outData = new AdvancedModTransfer();

        for (var w : gameWorlds.values())
            outData.writeString(w.getName())
                    .writeBoolean(amount >= w.getBeesRequired());

        outData.send("bss:unlock_worlds", player);
    }

}
