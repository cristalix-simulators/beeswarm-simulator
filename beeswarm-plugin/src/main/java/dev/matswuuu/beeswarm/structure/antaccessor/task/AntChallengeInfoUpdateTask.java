package dev.matswuuu.beeswarm.structure.antaccessor.task;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeManager;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntChallengeInfoUpdateTask implements Runnable {

    AntChallengeManager antChallengeManager;
    BoundingBox area;

    public AntChallengeInfoUpdateTask(AntChallengeManager antChallengeManager,
                                      AntChallengeConfiguration antChallengeConfiguration) {
        this.antChallengeManager = antChallengeManager;
        var area = antChallengeConfiguration.getAntField().getBoundingBox().clone();
        area.addHeight(8);
        area.setRadius(area.getRadius() + 2);
        this.area = area;
    }

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void run() {
        for (var e : Map.copyOf(antChallengeManager.getActive()).entrySet()) {
            var player = Bukkit.getPlayer(e.getKey());
            var data = e.getValue();

            if (data.isEnded() || !area.contains(player.getLocation())) {
                antChallengeManager.end(UserUtil.getUser(player));
                return;
            }

            ModTransferManager.get().send(ModTransferChannel.ANT_CHALLENGE_DATA_UPDATE, player,
                    data.getScore(), data.getCollected());
        }
    }

}
