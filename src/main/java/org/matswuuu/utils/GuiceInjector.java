package org.matswuuu.utils;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.AbstractManager;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.reflections.Reflections;

import java.util.Arrays;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuiceInjector {

    BeeSwarm beeSwarm;

    public GuiceInjector(BeeSwarm beeSwarm) {
        this.beeSwarm = beeSwarm;

        val injector = Guice.createInjector(new Module());
        val reflections = new Reflections("org.matswuuu");

        val pm = Bukkit.getPluginManager();

        val types = reflections.getSubTypesOf(AbstractManager.class);
        for (val c : types) {
            try {
                Bukkit.getLogger().info("§bguice preinitialization: " + c);

                val manager = injector.getInstance(c);
                manager.initialize();

                pm.registerEvents(manager, beeSwarm);

                val innerClasses = c.getDeclaredClasses();
                for (val innerC : innerClasses) {
                    val task = innerC.getAnnotation(RepeatingTask.class);
                    if (task == null) continue;

                    val runnable = (BukkitRunnable) innerC.getDeclaredConstructor(c).newInstance(manager);
                    runnable.runTaskTimer(beeSwarm, task.delay(), task.period());
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private class Module extends AbstractModule {

        @Override
        protected void configure() {
            bind(BeeSwarm.class).toInstance(beeSwarm);
        }

    }

}
