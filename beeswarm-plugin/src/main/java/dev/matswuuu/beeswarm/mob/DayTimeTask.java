package dev.matswuuu.beeswarm.mob;

import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.stereotype.Component;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DayTimeTask implements Runnable {

    boolean wasDay;

    @Override
    public void run() {
        var defaultWorld = Bukkit.getWorlds().getFirst();
        var time = defaultWorld.getTime();

        for (var world : Bukkit.getWorlds())
            world.setTime(time);

        var day = (time < 12_300) || (time > 23_850);
        if (wasDay && !day) {
            wasDay = false;
            new DayTimeChangeEvent(false).callEvent();
        } else if (!wasDay && day) {
            wasDay = true;
            new DayTimeChangeEvent(true).callEvent();
        }
    }

}
