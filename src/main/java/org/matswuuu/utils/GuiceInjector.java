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
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.Manager;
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

        val types = reflections.getTypesAnnotatedWith(Manager.class);
        for (val c : types) {
            Bukkit.getLogger().info("§bguice initialization: " + c);

            val manager = injector.getInstance(c);
            val interfaces = Arrays.asList(manager.getClass().getInterfaces());

            if (interfaces.contains(Listener.class))
                pm.registerEvents((Listener) manager, beeSwarm);
        }
    }

    private class Module extends AbstractModule {
        @Override
        protected void configure() {
            bind(BeeSwarm.class).toInstance(beeSwarm);
        }
    }
}
