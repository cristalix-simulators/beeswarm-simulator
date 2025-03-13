package dev.matswuuu.beeswarm.service.time;

import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DayTimeService {

    public static final int NIGHT = 12_300;
    public static final int DAY = 23_850;

    boolean wasDay;

    @Getter
    long time;

    private boolean isDay(long time) {
        return time < NIGHT || time > DAY;
    }

    private World getDefaultWorld() {
        var worlds = Bukkit.getWorlds();
        return worlds.getFirst();
    }

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void tick() {
        time = getDefaultWorld().getTime();

        for (var world : Bukkit.getWorlds()) {
            world.setTime(time);
        }

        var day = isDay(time);
        if (this.wasDay && !day) {
            this.wasDay = false;
            new DayTimeChangeEvent(false).callEvent();
        } else if (!this.wasDay && day) {
            this.wasDay = true;
            new DayTimeChangeEvent(true).callEvent();
        }
    }

    public boolean isDay() {
        return isDay(time);
    }

    public boolean isNight() {
        return !isDay();
    }

    public long getMillisUntilDay() {
        time = getDefaultWorld().getTime();
        if (time >= DAY) return 0;
        return (DAY - time + 24_000) % 24_000 * 50;
    }

}
