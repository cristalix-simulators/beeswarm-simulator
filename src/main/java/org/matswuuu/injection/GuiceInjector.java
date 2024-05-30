package org.matswuuu.injection;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.inject.Guice;
import com.google.inject.Injector;
import lombok.AccessLevel;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.reflections.Reflections;
import ru.cristalix.core.GlobalSerializers;

import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuiceInjector {

    private static GuiceInjector instance;

    Reflections reflections = new Reflections("org.matswuuu");
    Injector injector;
    BeeSwarmPlugin beeSwarm;

    public GuiceInjector(BeeSwarmPlugin beeSwarm) {
        instance = this;
        this.beeSwarm = beeSwarm;

        injector = Guice.createInjector(new Module(beeSwarm, this));
        val gsonManager = injector.getInstance(GsonManager.class);
        gsonManager.registerTypeAdapters();
        gsonManager.loadJsonCache();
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

    private <T> List<Class<? extends T>> getSubTypesOf(Class<T> type) {
        return reflections.getSubTypesOf(type).stream()
                .filter(c -> !c.isInterface() && !Modifier.isAbstract(c.getModifiers()))
                .toList();
    }

    private void injectManagers() {
        val pluginManager = Bukkit.getPluginManager();

        for (val clazz : getSubTypesOf(Manager.class)) {
            log.info(STR."§bGuice injection: \{clazz}");

            val manager = getInstance(clazz);

            val interfaces = Arrays.stream(clazz.getInterfaces()).toList();
            if (interfaces.contains(JsonSerializer.class) || interfaces.contains(JsonDeserializer.class)) {
                for (val genericInterface : clazz.getGenericInterfaces()) {
                    if (!(genericInterface instanceof ParameterizedType type)) continue;

                    val genericTypes = type.getActualTypeArguments();
                    for (val genericType : genericTypes) {
                        log.info(STR."§aRegistreting Gson Adapter \{genericType}");
                        GlobalSerializers.configure(builder ->
                                builder.registerTypeAdapter(genericType, manager));
                    }
                }
            }

            pluginManager.registerEvents(manager, beeSwarm);
        }
    }

    private void initializeManagers() {
        for (val c : getSubTypesOf(InitializableManager.class))
            getInstance(c).initialize();
    }

    @SneakyThrows
    private void initializeTasks() {
        for (val c : getSubTypesOf(Manager.class)) {
            val manager = getInstance(c);

            val managerTask = c.getAnnotation(RepeatingTask.class);
            if (managerTask != null) {
                val runnable = (BukkitRunnable) manager;
                runnable.runTaskTimer(beeSwarm, managerTask.delay(), managerTask.period());
            }

            for (val innerClazz : c.getDeclaredClasses()) {
                val task = innerClazz.getAnnotation(RepeatingTask.class);
                if (task != null) {
                    val runnable = (BukkitRunnable) innerClazz.getDeclaredConstructor(c).newInstance(manager);
                    runnable.runTaskTimer(beeSwarm, task.delay(), task.period());
                }
            }
        }
    }

    public void inject() {
        injectManagers();
        initializeManagers();
        initializeTasks();
    }

}