package dev.matswuuu.beeswarm.field.sprout;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutUpdaterTask {

    Map<String, Field> fields;
    SproutService sproutService;
    GamePlayerService gamePlayerService;
    SproutConfiguration sproutConfiguration;

    @NonFinal
    long nextSpawned;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void run() {
        var current = TimeUtil.millis();
        spawnRandom();

        for (var field : fields.values()) {
            var sprout = field.getSprout();
            if (sprout == null) continue;

            var rewardedPlayers = sproutService.getRewardedPlayers(sprout);
            var total = sprout.getTotal();

            var collected = sprout.getCollectedPollenMap();
            for (var player : gamePlayerService.getOnlinePlayers()) {
                var playerId = player.getUniqueId();
                ModTransferManager.get().send(MessageChannel.SPROUT_INFORMATION_UPDATE, player,
                        field.getName(),
                        collected.getOrDefault(playerId, 0L).intValue(),
                        (int) total,
                        rewardedPlayers.containsKey(playerId)
                );
            }

            if (sprout.getRemoveTime() < current) {
                sproutService.removeSprout(field);
            } else if (total >= sprout.getHealth()) {
                new SproutPopEvent(field, sprout).callEvent();
                sproutService.removeSprout(field);
            }
        }
    }

    private void spawnRandom() {
        var current = TimeUtil.millis();
        if (nextSpawned > current) return;

        nextSpawned = current +
                sproutConfiguration.getRandomSpawnTime().toMillis();

        var list = new ArrayList<>(fields.values());
        Collections.shuffle(list);
        list.stream()
                .filter(v -> v.getFieldColor() != Field.FieldColor.INFINITIVE &&
                        v.getSprout() == null)
                .findFirst()
                .ifPresent(field -> sproutService.spawnSprout(null, field));
    }

}
