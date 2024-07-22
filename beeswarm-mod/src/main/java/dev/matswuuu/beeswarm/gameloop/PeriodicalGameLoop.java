package dev.matswuuu.beeswarm.gameloop;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@UtilityClass
public class PeriodicalGameLoop {

    private final Map<Loop, Long> map = new HashMap<>();
// todo: Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
    static {
        Enginex.registerEvent(GameLoop.class, event -> {
            val current = System.currentTimeMillis();
            for (val e : map.entrySet()) {
                val loop = e.getKey();
                if (current - e.getValue() > loop.every) {
                    loop.consumer.run();
                    map.replace(loop, current);
                }
            }
        });
    }

    public void onTick(long time, TimeUnit timeUnit, Runnable consumer) {
        val every = timeUnit.toMillis(time);
        map.put(new Loop(consumer, every), 0L);
    }

    public void onTick(long time, Runnable consumer) {
        onTick(time, TimeUnit.MILLISECONDS, consumer);
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    private class Loop {
        Runnable consumer;
        long every;
    }

}
