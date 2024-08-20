package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Map;
import java.util.UUID;

@Scheduler(period = 5)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntChallengeTask implements Runnable {

    Map<UUID, PlayerAntChallengeData> active;
    BoundingBox area;

    public AntChallengeTask(AntChallengeManager antChallengeManager,
                            AntChallengeConfiguration antChallengeConfiguration) {
        this.active = antChallengeManager.getActive();
        this.area = antChallengeConfiguration.getAntField().getBoundingBox().addHeight(15);
    }

    @Override
    public void run() {
        for (var e : Map.copyOf(active).entrySet()) {
            var player = Bukkit.getPlayer(e.getKey());
            var user = UserUtil.getUser(player);
            var data = e.getValue();

            if (!area.contains(player.getLocation()) || data.isEnded()) end(user);

            ModTransferManager.get().send("bss:ant_update", player, data.getCollected());
        }
    }

}
