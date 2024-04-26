package org.matswuuu.command;

import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.matswuuu.user.User;

import java.util.concurrent.TimeUnit;

public abstract class AbstractUserCommand extends AbstractCommand {

    public AbstractUserCommand(String name, long cooldown, TimeUnit timeUnit, CommandHandler handler) {
        super(name, cooldown, timeUnit, handler);
    }

    public AbstractUserCommand(String name, long cooldown, TimeUnit timeUnit,
                               CommandHandler handler, String permission) {
        super(name, cooldown, timeUnit, handler, permission);
    }

    public AbstractUserCommand(String name, long cooldown, TimeUnit timeUnit,
                               CommandHandler handler, CommandPermission commandPermission) {
        super(name, cooldown, timeUnit, handler, commandPermission.getPermission());
    }

    abstract boolean execute(CommandSender sender, User target, String[] args);

    @Override
    public boolean execute(CommandSender commandSender, String[] args) {
        if (args.length == 0) {
            commandSender.sendMessage("beeswarm.command.playernotfound");
            return false;
        }

        val player = Bukkit.getPlayerExact(args[0]);
        if (player == null) {
            commandSender.sendMessage("beeswarm.command.playernotfound");
            return false;
        }

        User target = player.getBungeePlayer();
        return execute(commandSender, target, args);
    }

}
