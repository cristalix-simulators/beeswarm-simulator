package dev.matswuuu.beeswarm.structure.antaccessor.task;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeManager;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

import java.util.Map;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntChallengeInfoUpdateTask implements Runnable {

    AntChallengeManager antChallengeManager;
    BoundingBox area;

    public AntChallengeInfoUpdateTask(AntChallengeManager antChallengeManager,
                                      AntChallengeConfiguration antChallengeConfiguration) {
        this.antChallengeManager = antChallengeManager;
        this.area = antChallengeConfiguration.getAntField().getBoundingBox().addHeight(8);
    }

    @Override
    public void run() {
        for (var e : Map.copyOf(antChallengeManager.getActive()).entrySet()) {
            var player = Bukkit.getPlayer(e.getKey());
            var data = e.getValue();

            if (data.isEnded()) {
                antChallengeManager.end(UserUtil.getUser(player));
                return;
            }

            if (area.contains(player.getLocation())) {
                ModTransferManager.get().send(
                        ModTransferChannel.ANT_CHALLENGE_DATA_UPDATE, player, data.getScore(), data.getCollected());
            } else {
                antChallengeManager.end(UserUtil.getUser(player));
            }
        }
    }

}
