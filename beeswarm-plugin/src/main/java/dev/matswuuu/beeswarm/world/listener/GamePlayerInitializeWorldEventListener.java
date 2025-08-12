package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeWorldEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    BeeSwarmWorldService beeSwarmWorldService;
    SchedulerService schedulerService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var player = event.getPlayer();
        ModTransferManager.get().send(MessageChannel.CHANGE_WORLD, player, WorldName.START);
        schedulerService.runTaskLater(() -> beeSwarmWorldService.teleportToSpawn(player, WorldName.START), 1);
    }

}
