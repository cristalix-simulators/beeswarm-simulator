package dev.matswuuu.beeswarm.structure.antaccessor.task;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.mob.enemy.ant.lawnmower.Lawnmower;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeManager;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MCUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class LawnmowerMovementTask implements Runnable {

    @Qualifier("antChallengeConfiguration")
    AntChallengeConfiguration configuration;
    AntChallengeManager antChallengeManager;
    EnemyMobManager enemyMobManager;

    @Override
    public void run() {
        var current = System.currentTimeMillis();
        var lawnmowerArea = configuration.getLawnmowerArea();
        var radius = lawnmowerArea.getRadius();
        var mid = lawnmowerArea.getMid();
        var midX = mid.getX();
        var midZ = mid.getZ();

        for (var e : antChallengeManager.getActive().entrySet()) {
            var data = e.getValue();
            var round = data.getRound();
            if (round < configuration.getLawnmowerRound() - 4) continue;

            var player = Bukkit.getPlayer(e.getKey());
            var lawnmower = data.getLawnmower();

            if (lawnmower == null) {
                var additionalSpeed = (double) round / 125;
                var spawnDelay = 2 - additionalSpeed * 3;

                var spawnLocation = RandomUtil.getRandomElement(lawnmowerArea.getCornerLocations());
                var oppositeAngle = Math.atan2(spawnLocation.getZ() - midZ, spawnLocation.getX() - midX) + Math.PI;
                var x = (int) midX + radius * Math.cos(oppositeAngle);
                var z = (int) midZ + radius * Math.sin(oppositeAngle);
                var targetLocation = new Location(spawnLocation.getWorld(), x, spawnLocation.getY(), z);

                lawnmower = Lawnmower.builder()
                        .name("lawnmower")
                        .damage(40)
                        .speed(0.6 + additionalSpeed)
                        .width(1)
                        .height(3)
                        .spawnTime(current + spawnDelay * 1_000)
                        .spawnLocation(spawnLocation.clone().add(0, 3, 0))
                        .targetLocation(targetLocation.clone().add(0, 3, 0))
                        .build();

                ModTransferManager.get().send(ModTransferChannel.ANT_CHALLENGE_LAWNMOWER_PATH, player,
                        spawnLocation.getX(),
                        spawnLocation.getY(),
                        spawnLocation.getZ(),
                        targetLocation.getX(),
                        targetLocation.getY(),
                        targetLocation.getZ(),
                        spawnDelay
                );

                data.setLawnmower(lawnmower);
            } else {
                if (lawnmower.getEntity() == null && lawnmower.getSpawnTime() <= current) {
                    var entity = lawnmower.createEntity(lawnmower.getSpawnLocation());
                    enemyMobManager.removeEntity(player, lawnmower);

                    ModTransferManager.get().send(ModTransferChannel.ANT_CHALLENGE_LAWNMOWER_SPAWN, player,
                            lawnmower.getUuid(),
                            lawnmower.getWidth(),
                            lawnmower.getHeight(),
                            lawnmower.getTexture(),
                            3,
                            entity.id
                    );
                } else if (lawnmower.isArrived()) {
                    lawnmower.getEntity().die();
                    ModTransferManager.get().send(ModTransferChannel.REMOVE_ENTITY, player, lawnmower.getUuid());
                    data.setLawnmower(null);
                }
            }
        }
    }

}
