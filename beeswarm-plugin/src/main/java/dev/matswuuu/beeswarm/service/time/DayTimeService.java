package dev.matswuuu.beeswarm.service.time;

import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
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

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void tick() {
        var worlds = Bukkit.getWorlds();
        var defaultWorld = worlds.getFirst();
        time = defaultWorld.getTime();

        for (var world : worlds) {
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

}
