package org.matswuuu.injection;

import com.google.inject.Guice;
import com.google.inject.Injector;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.reflections.Reflections;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuiceInjector {

    private static GuiceInjector instance;

    Reflections reflections = new Reflections("org.matswuuu");
    Injector injector;
    BeeSwarmPlugin beeSwarm;
    GsonManager gsonManager;

    public GuiceInjector(BeeSwarmPlugin beeSwarm) {
        instance = this;
        this.beeSwarm = beeSwarm;

        injector = Guice.createInjector(new Module(beeSwarm, this));
        gsonManager = injector.getInstance(GsonManager.class);
        gsonManager.registerTypeAdapters();
    }

    @SuppressWarnings("unchecked")
    public <T> Set<T> getInstances(Class<T> clazz) {
        val instances = new HashSet<T>();

        for (val v : instance.injector.getAllBindings().values()) {
            val c = v.getProvider().get().getClass();
            if (Arrays.stream(c.getInterfaces()).toList().contains(clazz))
                instances.add((T) instance.injector.getInstance(c));
        }

        return instances;
    }

    public <T> T getInstance(Class<T> clazz) {
        return injector.getInstance(clazz);
    }

    private void injectManagers() {
        val pm = Bukkit.getPluginManager();

        val managers = reflections.getSubTypesOf(Manager.class);
        for (val clazz : filter(managers)) {
            Bukkit.getLogger().info(STR."§bGuice injection: \{clazz}");

            val manager = getInstance(clazz);
            gsonManager.registerTypeAdapter(manager);

            pm.registerEvents(manager, beeSwarm);
        }
    }

    private void initializeManagers() {
        val initializableManagers = reflections.getSubTypesOf(InitializableManager.class);
        for (val c : filter(initializableManagers))
            getInstance(c).initialize();
    }

    private void initializeTasks() {
        val managers = reflections.getSubTypesOf(Manager.class);
        for (val c : filter(managers)) {
            val manager = getInstance(c);
            val managerTask = c.getAnnotation(RepeatingTask.class);
            if (managerTask != null) {
                val runnable = (BukkitRunnable) manager;
                runnable.runTaskTimer(beeSwarm, managerTask.delay(), managerTask.period());
            }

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

    private void registerCommands() {
        val commands = reflections.getSubTypesOf(AbstractCommand.class);
        for (val c : filter(commands))
            injector.getInstance(c);
    }

    private <T> List<Class<? extends T>> filter(Set<Class<? extends T>> set) {
        return set.stream()
                .filter(c -> !c.isInterface() && !Modifier.isAbstract(c.getModifiers()))
                .toList();
    }

    public void inject() {
        injectManagers();
        gsonManager.build();

        initializeManagers();
        initializeTasks();
        registerCommands();
    }

}