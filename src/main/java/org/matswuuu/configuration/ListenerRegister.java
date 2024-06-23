package org.matswuuu.configuration;

import dev.matswuuu.AbstractSpringPlugin;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Setter(onMethod = @__(@Autowired))
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListenerRegister implements Listener {

    AbstractSpringPlugin plugin;
    List<? extends Listener> listeners;

    @PostConstruct
    public void init() {
        System.out.println(plugin);
        System.out.println(listeners);
        var pluginManager = Bukkit.getPluginManager();
        for (var listener : listeners)
            pluginManager.registerEvents(listener, plugin);
    }

}
