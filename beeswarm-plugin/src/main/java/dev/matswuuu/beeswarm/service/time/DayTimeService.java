package dev.matswuuu.beeswarm.service.time;

import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DayTimeService {

    public static final int NIGHT = 12_300;
    public static final int DAY = 23_850;

    boolean wasDay;

    @Setter
    @Getter
    long time;

    @PostConstruct
    public void init() {
        for (var world : Bukkit.getWorlds()) {
            world.setGameRuleValue("doDaylightCycle", "false");
        }
    }

    private boolean isDay(long time) {
        return time < NIGHT || time > DAY;
    }

    @BukkitSync
    @Scheduled(fixedRate = 250)
    public void tick() {
        var day = isDay(time);
        time += day ? 1 : 5;

        for (var world : Bukkit.getWorlds()) {
            world.setTime(time);
        }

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
        if (time >= DAY) return 0;
        return (DAY - time + 24_000) % 24_000 * 50;
    }

}
