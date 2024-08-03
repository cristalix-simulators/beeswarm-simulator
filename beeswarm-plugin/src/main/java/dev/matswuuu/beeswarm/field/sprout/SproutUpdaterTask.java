package dev.matswuuu.beeswarm.field.sprout;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.event.field.sprout.SproutPopEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Scheduler(period = 20 * 2)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutUpdaterTask implements Runnable {

    Cache<Sprout, Long> collectedPollenCache = new CacheBuilder<>()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    SproutManager sproutManager;
    long sproutFadeTime;

    @SuppressWarnings("ConstantConditions")
    @Override
    public void run() {
        var current = System.currentTimeMillis();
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

            if (collectedPollenCache.asMap().containsKey(sprout) &&
                    collectedPollenCache.getIfPresent(sprout) != collected) {
                var worldText = sprout.getWorldText();
                worldText.setText(Utils.formatNumber(collected) + "\\" + Utils.formatNumber(required));
            }
        }
    }

}
