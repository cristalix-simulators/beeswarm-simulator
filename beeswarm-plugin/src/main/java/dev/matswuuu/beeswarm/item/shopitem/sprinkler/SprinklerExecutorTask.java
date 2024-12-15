package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SprinklerExecutorTask implements Runnable {

    GamePlayerService gamePlayerService;
    FieldService fieldService;

    @NonFinal
    long tick = 1;

    @Override
    public void run() {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);
            var userStats = user.getStats();
            if (sprinkler == null || tick % userStats.get(Stats.SPRINKLER_RATE) != 0) continue;

            var radius = userStats.get(Stats.SPRINKLER_RADIUS).intValue();
            for (var construction : sprinkler.getConstructions()) {
                var mid = construction.getFlowerBlock().getLocation().getBlock();
                var loc1 = mid.getRelative(radius, 0, radius).getLocation();
                var loc2 = mid.getRelative(-radius, 0, -radius).getLocation();

                for (var l : Utils.getVolume(loc1, loc2)) {
                    var fb = fieldService.getFlowerBlock(l.getBlock());
                    if (fb != null) fb.increase();
                }
            }
        }

        tick++;
    }

}
