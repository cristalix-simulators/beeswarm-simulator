package dev.matswuuu.beeswarm.structure.antaccessor.task;

import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeManager;
import dev.matswuuu.beeswarm.structure.antaccessor.PlayerAntChallengeData;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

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
            var user = UserUtil.getUser(player);
            var data = e.getValue();

            if (!area.contains(player.getLocation()) || data.isEnded())
                antChallengeManager.end(user);

            ModTransferManager.get().send("bss:ant_update", player, data.getCollected());
        }
    }

}
