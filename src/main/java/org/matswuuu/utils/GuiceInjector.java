package org.matswuuu.utils;

import com.google.inject.Guice;
import com.google.inject.Injector;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
import org.reflections.Reflections;

import java.util.Arrays;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuiceInjector {
    public static GuiceInjector guiceInjector;

    Injector injector = Guice.createInjector();

    public GuiceInjector() {
        guiceInjector = this;

        val reflections = new Reflections("org.matswuuu");

        val types = reflections.getTypesAnnotatedWith(Manager.class);
        for (val c : types) {
            Bukkit.getLogger().info("guice initialization: " + c);

            val manager = injector.getInstance(c);
            val interfaces = Arrays.asList(manager.getClass().getInterfaces());

            if (interfaces.contains(Listener.class)) {
                val pm = Bukkit.getPluginManager();
                pm.registerEvents((Listener) manager, BeeSwarm.instance);
            }
        }
    }
}
