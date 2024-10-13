package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.world.BeeSwarmWorld;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WorldScreenEventListener {

    BeeSwarmWorldService beeSwarmWorldService;
    Map<String, BeeSwarmWorld> gameWorlds;

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerJoin(GamePlayerInitializeEvent<User> event) {
        var player = event.getPlayer();

        ModTransferManager.get().send(ModTransferChannel.CHANGE_WORLD, player, "start");
        loadWorlds(player);
        beeSwarmWorldService.teleportToSpawn(player, "start");
    }

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        beeSwarmWorldService.teleportToSpawn(event.getPlayer(), "start");
    }

    private void loadWorlds(Player player) {
        var total = gameWorlds.size();
        var names = gameWorlds.keySet();
        var localizedNames = gameWorlds.values().stream()
                .map(BeeSwarmWorld::getLocalizedName)
                .toList();
        var descriptions = gameWorlds.values().stream()
                .map(BeeSwarmWorld::getDescription)
                .toList();

        ModTransferManager.get().send(ModTransferChannel.WORLDS_LOAD, player,
                total, names, localizedNames, descriptions);
    }

    @MessageHandler(ModTransferChannel.WORLD_SCREEN_UPDATE)
    public void updateWorldScreen(@Sender User user) {
        var beesAmount = ObjectUtils.countNotNull(user.getBees());
        var states = gameWorlds.values().stream()
                .map(w -> beesAmount < w.getBeesRequired())
                .toList();
        var unlocked = states.stream().filter(state -> !state).count();

        ModTransferManager.get().send(ModTransferChannel.WORLD_SCREEN_OPEN, user, unlocked, states);
    }

}
