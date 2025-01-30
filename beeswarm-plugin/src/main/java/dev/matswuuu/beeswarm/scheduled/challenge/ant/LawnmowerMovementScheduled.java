package dev.matswuuu.beeswarm.scheduled.challenge.ant;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.lawnmower.Lawnmower;
import dev.matswuuu.beeswarm.service.challenge.ant.AntChallengeService;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

import static dev.matswuuu.beeswarm.ModTransferChannel.ANT_CHALLENGE_LAWNMOWER_PATH;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LawnmowerMovementScheduled {

    AntChallengeConfiguration challengeConfiguration;
    AntChallengeService antChallengeService;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void run() {
        var current = System.currentTimeMillis();
        var lawnmowerArea = challengeConfiguration.getLawnmowerArea();
        var radius = lawnmowerArea.getRadius();
        var mid = lawnmowerArea.getMid();
        var midX = mid.getX();
        var midZ = mid.getZ();

        for (var e : antChallengeService.getActive().entrySet()) {
            var data = e.getValue();
            var round = data.getRound();
            if (round < challengeConfiguration.getLawnmowerRound() - 4) continue;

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

                ModTransferManager.get().send(ANT_CHALLENGE_LAWNMOWER_PATH, player,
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
//                    ModTransferManager.get().send(ModTransferChannel.ANT_CHALLENGE_LAWNMOWER_SPAWN, player,
//                            lawnmower.getUuid(),
//                            lawnmower.getWidth(),
//                            lawnmower.getHeight(),
//                            lawnmower.getTexture(),
//                            3D,
//                            entity.id
//                    );
                } else if (lawnmower.isArrived()) {
                    lawnmower.getEntity().die();
//                    ModTransferManager.get().send(ModTransferChannel.REMOVE_ENTITY, player, lawnmower.getUuid());
                    data.setLawnmower(null);
                }
            }
        }
    }

}
