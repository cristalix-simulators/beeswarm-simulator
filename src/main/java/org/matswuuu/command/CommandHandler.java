package org.matswuuu.command;

import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.utils.annotations.Manager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Singleton
@Manager
public class CommandHandler {

    public void register(Command command) {
        Bukkit.getCommandMap().register(command.getName(), command);
    }

}
