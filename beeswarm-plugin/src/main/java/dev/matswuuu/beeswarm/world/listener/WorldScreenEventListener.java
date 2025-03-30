package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.BeeSwarmWorld;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldScreenEventListener {

    BeeSwarmWorldService beeSwarmWorldService;
    SchedulerService schedulerService;
    Map<String, BeeSwarmWorld> gameWorlds;

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerJoin(GamePlayerInitializeEvent<User> event) {
        var player = event.getPlayer();

        ModTransferManager.get().send(MessageChannel.CHANGE_WORLD, player, WorldName.START);
        loadWorlds(player);

        schedulerService.runTaskLater(() -> beeSwarmWorldService.teleportToSpawn(player, WorldName.START), 1);
    }

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        beeSwarmWorldService.teleportToSpawn(event.getPlayer(), WorldName.START);
    }

    private void loadWorlds(Player player) {
        var total = gameWorlds.size();
        var names = gameWorlds.values().stream()
                .map(BeeSwarmWorld::getMapName)
                .toList();
        var localizedNames = gameWorlds.values().stream()
                .map(BeeSwarmWorld::getLocalizedName)
                .toList();
        var descriptions = gameWorlds.values().stream()
                .map(BeeSwarmWorld::getDescription)
                .toList();

        ModTransferManager.get().send(MessageChannel.WORLDS_LOAD, player,
                total, names, localizedNames, descriptions);
    }

    @MessageHandler(MessageChannel.WORLD_SCREEN_UPDATE)
    public void updateWorldScreen(@Sender User user) {
        var beesAmount = user.getBees().getAmount();
        var states = gameWorlds.values().stream()
                .map(w -> beesAmount < w.getBeesRequired())
                .toList();
        var unlocked = states.stream().filter(state -> !state).count();

        ModTransferManager.get().send(MessageChannel.WORLD_SCREEN_OPEN, user, unlocked, states);
    }

}
