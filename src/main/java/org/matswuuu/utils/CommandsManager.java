package org.matswuuu.utils;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.bukkit.command.CommandExecutor;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.annotations.Cmd;
import org.matswuuu.utils.annotations.Manager;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;

@Manager
@Singleton
public class CommandsManager {

    @Inject
    public CommandsManager(BeeSwarm beeSwarm) {
        val reflections = new Reflections("org.matswuuu");

        for (val c : reflections.getTypesAnnotatedWith(Cmd.class)) {
            try {
                val cmd = c.getAnnotation(Cmd.class);
                val executor = (CommandExecutor) c.getDeclaredConstructor().newInstance();
                System.out.println(beeSwarm.getCommand(cmd.name()));
                beeSwarm.getCommand(cmd.name()).setExecutor(executor);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                     NoSuchMethodException ignore) {}
        }
    }
}
