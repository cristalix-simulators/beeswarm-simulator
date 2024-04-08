package org.matswuuu.mob;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.events.DayTimeChangeEvent;
import org.matswuuu.events.mob.EventMobSpawnEvent;
import org.matswuuu.events.mob.PlayerEnemyMobSpawnEvent;
import org.matswuuu.mob.enemymob.event.viciousbee.RogueViciousBee;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.UUID;

@RepeatingTask(period = 20)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DayTimeTask extends BukkitRunnable {
    boolean wasDay;

    @Override
    public void run() {
        val defaultWorld = Bukkit.getWorld("start");
        val time = defaultWorld.getTime();

        for (val world : Bukkit.getWorlds())
            world.setTime(time);

        val day = (time < 12_300) || (time > 23_850);
        if (wasDay && !day) {
            wasDay = false;
            new DayTimeChangeEvent(false).callEvent();

            new EventMobSpawnEvent(new RogueViciousBee()).callEvent();
        } else if (!wasDay && day) {
            wasDay = true;
            new DayTimeChangeEvent(true).callEvent();
        }
    }
}
