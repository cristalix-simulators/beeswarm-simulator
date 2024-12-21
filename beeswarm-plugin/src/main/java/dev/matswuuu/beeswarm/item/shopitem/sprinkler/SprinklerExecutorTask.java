package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerExecutorTask {

    GamePlayerService gamePlayerService;
    FieldService fieldService;
    SchedulerService schedulerService;

    @NonFinal
    long tick = 1;

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void tick() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);
            var userStatName = user.getStatMap();
            if (sprinkler == null || tick % userStatName.getValue(StatName.SPRINKLER_RATE) != 0) continue;

            var radius = (int) userStatName.getValue(StatName.SPRINKLER_RADIUS);
            for (var construction : sprinkler.getConstructions()) {
                var mid = construction.getLocation().getBlock();
                var loc1 = mid.getRelative(radius, 0, radius).getLocation();
                var loc2 = mid.getRelative(-radius, 0, -radius).getLocation();

                var blocks = Utils.getVolume(loc1, loc2);
                for (var l : blocks) {
                    var fb = fieldService.getFlowerBlock(l);
                    if (fb != null) schedulerService.runTask(fb::increase);
                }
            }
        }

        tick++;
    }

}
