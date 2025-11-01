package dev.matswuuu.beeswarm.item.sprinkler;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.field.flower.state.FlowerWaterStateService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerScheduled {

    GamePlayerService gamePlayerService;
    FieldService fieldService;
    FlowerWaterStateService waterStateService;

    @NonFinal
    long tick = 1;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void tick() {
        for (var user : gamePlayerService.<User>getOnlineGamePlayers()) {
            var sprinkler = (ServerSprinkler) user.getEquipment(EquipmentKey.SPRINKLER);
            var userStatName = user.getStatMap();
            if (sprinkler == null || tick % userStatName.getValue(StatName.SPRINKLER_RATE) != 0) continue;

            var radius = (int) userStatName.getValue(StatName.SPRINKLER_RADIUS);
            for (var construction : sprinkler.getConstructions()) {
                var mid = construction.getLocation().getBlock();
                var loc1 = mid.getRelative(radius, 0, radius).getLocation();
                var loc2 = mid.getRelative(-radius, 0, -radius).getLocation();

                var blocks = Utils.getVolume(loc1, loc2);
                for (var l : blocks) {
                    var flowerBlock = fieldService.getFlowerBlock(l);
                    if (flowerBlock != null) {
                        flowerBlock.increase();
                        waterStateService.water(flowerBlock, 2_000);
                    }
                }
            }
        }

        tick++;
    }

}
