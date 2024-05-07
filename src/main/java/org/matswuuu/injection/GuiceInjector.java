package org.matswuuu.injection;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.protocol.Mod;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.reflections.Reflections;

import java.lang.reflect.Modifier;
import java.sql.Ref;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuiceInjector {

    Reflections reflections = new Reflections("org.matswuuu");
    Injector injector;
    BeeSwarm beeSwarm;

    public GuiceInjector(BeeSwarm beeSwarm) {
        this.beeSwarm = beeSwarm;

        injector = Guice.createInjector(new Module(beeSwarm));

        injectManagers();
        initializeManagers();
        initializeTasks();
    }

    private void injectManagers() {
        val pm = Bukkit.getPluginManager();

        val managers = reflections.getSubTypesOf(Manager.class);
        for (val clazz : filter(managers)) {
            Bukkit.getLogger().info("§bguice initialization: " + clazz);

            val manager = injector.getInstance(clazz);
            pm.registerEvents(manager, beeSwarm);
        }
    }

    private void initializeManagers() {
        val initializableManagers = reflections.getSubTypesOf(InitializableManager.class);
        for (val c : filter(initializableManagers))
            injector.getInstance(c).initialize();
    }

    private void initializeTasks() {
        val managers = reflections.getSubTypesOf(Manager.class);
        for (val c : filter(managers)) {
            val manager = injector.getInstance(c);

            for (val innerClazz : c.getDeclaredClasses()) {
                val task = innerClazz.getAnnotation(RepeatingTask.class);
                if (task == null) continue;

                try {
                    val runnable = (BukkitRunnable) innerClazz.getDeclaredConstructor(c).newInstance(manager);
                    runnable.runTaskTimer(beeSwarm, task.delay(), task.period());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private <T> List<Class<? extends T>> filter(Set<Class<? extends T>> set) {
        return set.stream()
                .filter(c -> !c.isInterface() && !Modifier.isAbstract(c.getModifiers()))
                .toList();
    }

}
