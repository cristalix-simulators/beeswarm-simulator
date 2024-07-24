package dev.matswuuu.beeswarm.item.special.sprout;

import dev.matswuuu.beeswarm.item.special.sprout.data.Sprout;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Scheduler(period = 20 * 2)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutUpdaterTask implements Runnable {

    SproutManager sproutManager;
    Map<String, Sprout> sprouts;

    @Override
    public void run() {
        var current = System.currentTimeMillis();
        for (var sprout : Set.copyOf(sprouts.values())) {
            for (var data : Set.copyOf(sprout.getActive().keySet())) {
                if (data.getTimeCreated() < current - TimeUnit.MINUTES.toMillis(5)) {
                    sproutManager.removeSprout(sprout, data);
                    return;
                }

                long collected = data.getCollected().values().stream()
                        .reduce(0L, Long::sum);
                var required = data.getRequired();

                if (collected >= required) {
                    sproutManager.popSprout(sprout, data);
                    return;
                }

                var worldText = data.getWorldText();
                worldText.setText(Utils.formatNumber(collected) + "\\" + Utils.formatNumber(required));
            }
        }
    }

}
