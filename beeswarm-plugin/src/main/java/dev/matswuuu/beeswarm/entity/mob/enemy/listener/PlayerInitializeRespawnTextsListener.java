package dev.matswuuu.beeswarm.entity.mob.enemy.listener;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerInitializeRespawnTextsListener {

    GameWorldService gameWorldService;
    Map<String, Location> enemyMobsSpawnPoints;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var respawnTime = user.getStats().get(Stats.MOB_RESPAWN_TIME);

        var args = new ArrayList<>();
        for (var mob : user.getMobs()) {
            var mobId = mob.getOriginalName();
            var spawnLocation = enemyMobsSpawnPoints.get(mobId);
            var gameWorld = gameWorldService.getGameWorld(spawnLocation.getWorld());

            var respawnCooldown = mob.getRespawnCooldown();
            Collections.addAll(args,
                    mobId,
                    gameWorld.getName(),
                    (int) (respawnCooldown - respawnCooldown * respawnTime),
                    mob.getTimeCreated(),
                    spawnLocation.getX(),
                    spawnLocation.getY() + 2,
                    spawnLocation.getZ()
            );
        }
        args.addFirst(args.size() / 7);

        ModTransferManager.get().send(ModTransferChannel.MOB_RESPAWN_TEXTS_LOAD, user, args.toArray());
    }

}
