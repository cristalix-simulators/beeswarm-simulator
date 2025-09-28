package dev.matswuuu.beeswarm.challenge.ant.scheduled;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.challenge.ant.AntChallengeService;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntChallengeInfoUpdateScheduled {

    AntChallengeService antChallengeService;
    BoundingBox area;

    public AntChallengeInfoUpdateScheduled(AntChallengeService antChallengeService,
                                           AntChallengeConfiguration antChallengeConfiguration) {
        this.antChallengeService = antChallengeService;
        var area = antChallengeConfiguration.getAntField().getBoundingBox().clone();
        area.addHeight(8);
        area.setRadius(area.getRadius() + 2);
        this.area = area;
    }

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        // Avoid underlying ConcurrentModificationException
        var removed = new HashSet<UUID>();

        for (var e : antChallengeService.getActive().entrySet()) {
            var playerId = e.getKey();
            var player = Bukkit.getPlayer(playerId);
            var data = e.getValue();

            if (data.isEnded() || player == null || !area.contains(player.getLocation())) {
                removed.add(playerId);
                continue;
            }

            ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_DATA_UPDATE, player,
                    data.getScore(), data.getCollected());
        }

        for (var playerId : removed) {
            antChallengeService.endChallenge(playerId);
        }
    }

}
