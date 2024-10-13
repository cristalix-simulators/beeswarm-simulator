package dev.matswuuu.beeswarm.field.sprout;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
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
    FieldService fieldService;
    SproutManager sproutManager;
    SproutConfiguration sproutConfiguration;
    Map<String, Field> fields;

    @NonFinal
    long nextSpawned;

    @Override
    public void run() {
        var current = System.currentTimeMillis();
        var sproutFadeTime = sproutConfiguration.getFadeTime().toMillis();
        spawnRandom();

        for (var e : sproutManager.getSprouts().entrySet()) {
            var sprout = e.getValue();

            if (sprout.getTimeCreated() < current - sproutFadeTime) {
                new SproutRemoveEvent(e.getKey(), sprout).callEvent();
                sproutManager.removeSprout(sprout);
                return;
            }

            long collected = sprout.getCollected().values().stream().reduce(0L, Long::sum);
            var required = sprout.getRequired();

            if (collected >= required) {
                new SproutPopEvent(e.getKey(), sprout).callEvent();
                sproutManager.removeSprout(sprout);
                return;
            }

            var collectedPollen = collectedPollenCache.getIfPresent(sprout);
            if (collectedPollen == null || collectedPollen != collected)
                sprout.getWorldText().setText(
                        Utils.formatNumber(collected) + "/" + Utils.formatNumber(required));
        }
    }

    private void spawnRandom() {
        if (nextSpawned > System.currentTimeMillis()) return;

        nextSpawned = System.currentTimeMillis() +
                sproutConfiguration.getRandomSpawnTime().toMillis();

        var field = fieldService.getRandomField(Field.FieldColor.ANY, Long.MAX_VALUE);
        sproutManager.spawnSprout(null, field);
    }

}
