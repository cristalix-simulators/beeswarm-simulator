package org.matswuuu.command;

import com.google.inject.Singleton;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.matswuuu.injection.Manager;

@Singleton
public class CommandHandler implements Manager {

    @Override
    public void initialize() {

    }

    public void register(Command command) {
        Bukkit.getCommandMap().register(command.getName(), command);
    }

}
