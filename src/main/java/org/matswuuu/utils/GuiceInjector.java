package org.matswuuu.utils;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;
import me.func.protocol.Mod;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
import org.matswuuu.annotations.RepeatingTask;
import org.reflections.Reflections;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.worldtext.IWorldTextModule;

import java.lang.reflect.InvocationTargetException;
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

        val types = reflections.getTypesAnnotatedWith(Manager.class);
        for (val c : types) {
            Bukkit.getLogger().info("§bguice initialization: " + c);

            val manager = injector.getInstance(c);
            val interfaces = Arrays.asList(manager.getClass().getInterfaces());

            if (interfaces.contains(Listener.class))
                pm.registerEvents((Listener) manager, beeSwarm);

            val innerClasses = c.getDeclaredClasses();
            for (val innerC : innerClasses) {
                val task = innerC.getAnnotation(RepeatingTask.class);
                if (task == null) continue;

                try {
                    val runnable = (BukkitRunnable) innerC.getDeclaredConstructor(c).newInstance(manager);
                    runnable.runTaskTimer(beeSwarm, task.delay(), task.period());
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                         NoSuchMethodException e) {
                    throw new RuntimeException(e);
                }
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
