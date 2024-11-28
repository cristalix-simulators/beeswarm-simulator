package dev.matswuuu.beeswarm.mod.service.scheduler;

import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SchedulerService implements Manager {

    Map<Loop, Long> map = new HashMap<>();
    // Используем свой шедулер, т.к. вариант с ивентом/шедулером из клиентапи
    // напрямую зависит от фпс
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Override
    public void initialize() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                val current = System.currentTimeMillis();
                for (val e : map.entrySet()) {
                    val loop = e.getKey();
                    if (current - e.getValue() > loop.every) {
                        loop.consumer.run();
                        map.replace(loop, current);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 10, TimeUnit.MILLISECONDS);
    }

    @Override
    public void disable() {
        scheduler.shutdownNow();
    }

    public void registerRunnable(long time, TimeUnit timeUnit, Runnable consumer) {
        val every = timeUnit.toMillis(time);
        map.put(new Loop(consumer, every), 0L);
    }

    public void registerRunnable(long milliseconds, Runnable consumer) {
        registerRunnable(milliseconds, TimeUnit.MILLISECONDS, consumer);
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    private static class Loop {
        Runnable consumer;
        long every;
    }

}
