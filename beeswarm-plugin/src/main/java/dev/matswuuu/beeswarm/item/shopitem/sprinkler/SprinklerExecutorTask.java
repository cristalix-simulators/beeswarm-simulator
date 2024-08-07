package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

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
            if (sprinkler == null || tick % sprinkler.getRate() != 0) continue;

            var radius = sprinkler.getRadius();
            for (var e : sprinkler.getBlocks().entrySet()) {
                var mid = e.getKey().getLocation().getBlock();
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
