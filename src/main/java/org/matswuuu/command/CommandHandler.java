package org.matswuuu.command;

import com.google.inject.Singleton;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.matswuuu.utils.annotations.Manager;

@Singleton
@Manager
public class CommandHandler {

    public void register(Command command) {
        Bukkit.getCommandMap().register(command.getName(), command);
    }

}
