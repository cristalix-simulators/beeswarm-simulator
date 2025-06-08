package dev.matswuuu.beeswarm.entity.mob;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.DefaultHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobService {

    GameWorldService gameWorldService;

    public Location getSpawnLocation(EnemyMob mob) {
        var path = new String[]{"enemy-mob", mob.getOriginalName()};
        return gameWorldService.getUniquePointLocation(path);
    }

    public void updateMobInfo(User gamePlayer, EnemyMob mob) {
        var mobId = mob.getOriginalName();
        var spawnLocation = getSpawnLocation(mob);
        var gameWorld = gameWorldService.getGameWorld(spawnLocation.getWorld());

        ModTransferManager.get().sendBulk(MessageChannel.MOB_INFO_UPDATE, gamePlayer,
            mobId,
            gameWorld.getName(),
            mob.getRespawnCooldown(),
            mob.getTimeCreated(),
            spawnLocation.toVector()
        );
    }

}
