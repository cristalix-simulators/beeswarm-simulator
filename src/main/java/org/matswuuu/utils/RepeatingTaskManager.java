package org.matswuuu.utils;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;

@Manager
@Singleton
public class RepeatingTaskManager {
    @Inject
    public RepeatingTaskManager(BeeSwarm beeSwarm) {
        val reflections = new Reflections("org.matswuuu");

        val classes = reflections.getTypesAnnotatedWith(RepeatingTask.class);
        for (val c : classes) {
            try {
                val runnable = (BukkitRunnable) c.getDeclaredConstructor().newInstance();
                val task = c.getAnnotation(RepeatingTask.class);

                runnable.runTaskTimer(beeSwarm, task.delay(), task.period());
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                     NoSuchMethodException ignore) {}
        }
    }
}
