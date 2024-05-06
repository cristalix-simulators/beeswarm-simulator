package org.matswuuu.command;

import com.google.inject.Singleton;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.matswuuu.AbstractManager;

@Singleton
public class CommandHandler implements AbstractManager {

    public void register(Command command) {
        Bukkit.getCommandMap().register(command.getName(), command);
    }

}
