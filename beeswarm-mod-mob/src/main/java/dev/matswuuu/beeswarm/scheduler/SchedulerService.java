package dev.matswuuu.beeswarm.scheduler;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.service.logger.LoggingService;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.Collection;
import java.util.HashSet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SchedulerService implements Manager {

    Collection<Loop> loops = new HashSet<>();

    @Override
    public void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            try {
                val current = System.currentTimeMillis();

                for (val loop : loops) {
                    if (current - loop.last >= loop.every) {
                        loop.runnable.run();
                        loop.last = current;
                    }
                }
            } catch (Exception e) {
                LoggingService.error("Error while executing async task {}", e);
            }
        });
    }

    public Loop registerRunnable(long time, TimeUnit timeUnit, Runnable runnable) {
        val every = timeUnit.toMillis(time);
        val loop = new Loop(runnable, every);
        loops.add(loop);
        return loop;
    }

    public Loop registerRunnable(long milliseconds, Runnable runnable) {
        return registerRunnable(milliseconds, TimeUnit.MILLISECONDS, runnable);
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Data
    public static class Loop {

        Runnable runnable;
        long every;

        @NonFinal
        long last;

    }

}
