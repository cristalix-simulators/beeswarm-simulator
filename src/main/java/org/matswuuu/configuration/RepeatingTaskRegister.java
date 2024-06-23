package org.matswuuu.configuration;

import dev.matswuuu.AbstractSpringPlugin;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Setter(onMethod = @__(@Autowired))
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RepeatingTaskRegister implements Listener {

    AbstractSpringPlugin plugin;
    List<? extends BukkitRunnable> runnables;

    @PostConstruct
    public void init() {
        for (var runnable : runnables) {
            var annotation = runnable.getClass().getAnnotation(RepeatingTask.class);
            runnable.runTaskTimer(plugin, annotation.delay(), annotation.period());
        }
    }

}