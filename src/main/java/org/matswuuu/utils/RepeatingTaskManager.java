package org.matswuuu.utils;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.Manager;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;

@Singleton
public class RepeatingTaskManager implements Manager {

    @Inject
    public RepeatingTaskManager(BeeSwarmPlugin beeSwarm) {
        val reflections = new Reflections("org.matswuuu");

        for (val c : reflections.getTypesAnnotatedWith(RepeatingTask.class)) {
            try {
                val runnable = (BukkitRunnable) c.getDeclaredConstructor().newInstance();
                val task = c.getAnnotation(RepeatingTask.class);

                runnable.runTaskTimer(beeSwarm, task.delay(), task.period());
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                     NoSuchMethodException ignore) {}
        }
    }

}
