package dev.matswuuu.beeswarm.field.sprout;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Scheduler(period = 20 * 2)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutUpdaterTask implements Runnable {

    Cache<Sprout, Long> collectedPollenCache = new CacheBuilder<>()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();
    FieldService fieldService;
    Map<String, Field> fields;
    SproutManager sproutManager;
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

            if (sprout.getRemoveTime() < current) {
                new SproutRemoveEvent(field, sprout).callEvent();
                sproutManager.removeSprout(field, sprout);
                continue;
            }

            var total = sprout.getTotal();
            if (total >= sprout.getRequired()) {
                new SproutPopEvent(field, sprout).callEvent();
                sproutManager.removeSprout(field, sprout);
                continue;
            }

            for (var e : sprout.getCollected().entrySet()) {
                ModTransferManager.get().send(ModTransferChannel.SPROUT_INFORMATION_UPDATE, e.getKey(),
                        field.getName(),
                        e.getValue().intValue(),
                        total
                );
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
