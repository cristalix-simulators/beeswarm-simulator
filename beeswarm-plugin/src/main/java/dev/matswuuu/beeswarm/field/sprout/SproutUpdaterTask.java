package dev.matswuuu.beeswarm.field.sprout;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Scheduler(period = 20 * 2)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutUpdaterTask implements Runnable {

    Cache<Sprout, Long> collectedPollenCache = new CacheBuilder<>()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();
    SproutManager sproutManager;
    SproutConfiguration sproutConfiguration;
    Map<String, Field> fields;

    @NonFinal
    long nextSpawned;

    @Override
    public void run() {
        var current = System.currentTimeMillis();

        if (nextSpawned < System.currentTimeMillis()) {
            var field = RandomUtil.getRandomElement(fields.values());
            sproutManager.createSprout(null, field);
            nextSpawned = System.currentTimeMillis() +
                    sproutConfiguration.getRandomSpawnTime().toMillis();
        }
        
        var sproutFadeTime = sproutConfiguration.getFadeTime().toMillis();

        for (var e : sproutManager.getSprouts().entrySet()) {
            var sprout = e.getValue();

            if (sprout.getTimeCreated() < current - sproutFadeTime) {
                new SproutRemoveEvent(e.getKey(), sprout).callEvent();
                return;
            }

            long collected = sprout.getCollected().values().stream().reduce(0L, Long::sum);
            var required = sprout.getRequired();

            if (collected >= required) {
                new SproutPopEvent(e.getKey(), sprout).callEvent();
                return;
            }

            var collectedPollen = collectedPollenCache.getIfPresent(sprout);
            if (collectedPollen == null || collectedPollen != collected)
                sprout.getWorldText().setText(
                        Utils.formatNumber(collected) + "/" + Utils.formatNumber(required));
        }
    }

}
