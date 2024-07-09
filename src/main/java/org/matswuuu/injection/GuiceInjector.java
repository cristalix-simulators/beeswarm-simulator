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
        var gsonManager = injector.getInstance(GsonManager.class);
        gsonManager.registerTypeAdapters();
        gsonManager.loadJsonCache();
    }

    @SuppressWarnings("unchecked")
    public <T> Set<T> getInstances(Class<T> clazz) {
        var instances = new HashSet<T>();

        for (var v : instance.injector.getAllBindings().values()) {
            var c = v.getProvider().get().getClass();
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
        var pluginManager = Bukkit.getPluginManager();

        for (var clazz : getSubTypesOf(Manager.class)) {
            log.info(STR."§bGuice injection: \{clazz}");

            var manager = getInstance(clazz);

            var interfaces = Arrays.stream(clazz.getInterfaces()).toList();
            if (interfaces.contains(JsonSerializer.class) || interfaces.contains(JsonDeserializer.class)) {
                for (var genericInterface : clazz.getGenericInterfaces()) {
                    if (!(genericInterface instanceof ParameterizedType type)) continue;

                    var genericTypes = type.getActualTypeArguments();
                    for (var genericType : genericTypes) {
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
        for (var c : getSubTypesOf(InitializableManager.class))
            getInstance(c).initialize();
    }

    public void inject() {
        injectManagers();
        initializeManagers();
    }

}