package dev.matswuuu.beeswarm.field.sprout;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.stereotype.Component;

import java.util.Map;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutUpdaterTask implements Runnable {

    Map<String, Field> fields;
    FieldService fieldService;
    SproutManager sproutManager;
    GamePlayerService gamePlayerService;
    SproutConfiguration sproutConfiguration;

    @NonFinal
    long nextSpawned;

    @Override
    public void run() {
        var current = TimeUtil.now();
        spawnRandom();

        for (var field : fields.values()) {
            var sprout = field.getSprout();
            if (sprout == null) continue;

            var rewardedPlayers = sproutManager.getRewardedPlayers(sprout);
            var total = sprout.getTotal();

            var collected = sprout.getCollected();
            for (var player : gamePlayerService.getOnlinePlayers()) {
                var playerId = player.getUniqueId();
                ModTransferManager.get().send(ModTransferChannel.SPROUT_INFORMATION_UPDATE, player,
                        field.getName(),
                        collected.getOrDefault(playerId, 0L).intValue(),
                        (int) total,
                        rewardedPlayers.containsKey(playerId)
                );
            }

            if (sprout.getRemoveTime() < current) {
                sproutManager.removeSprout(field);
            } else if (total >= sprout.getHealth()) {
                new SproutPopEvent(field, sprout).callEvent();
                sproutManager.removeSprout(field);
            }
        }
    }

    private void spawnRandom() {
        var current = TimeUtil.now();
        if (nextSpawned > current) return;

        nextSpawned = current +
                sproutConfiguration.getRandomSpawnTime().toMillis();

        var field = fieldService.getRandomField(Field.FieldColor.ANY, Long.MAX_VALUE);
        sproutManager.spawnSprout(null, field);
    }

}
