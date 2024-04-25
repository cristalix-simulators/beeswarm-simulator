package org.matswuuu.command;

import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.matswuuu.user.User;

public abstract class AbstractUserCommand extends Command {

    public AbstractUserCommand(String name, CommandHandler handler) {
        super(name);
        this.usageMessage = "/" + name + " <player> ";
        handler.register(this);
    }

    public AbstractUserCommand(String name, CommandHandler handler, String permission) {
        this(name, handler);
        this.permission = permission;
    }

    public AbstractUserCommand(String name, CommandHandler handler, CommandPermission commandPermission) {
        this(name, handler, commandPermission.getPermission());
    }

    abstract boolean execute(User user, String s, String[] args);

    @Override
    public boolean execute(CommandSender commandSender, String s, String[] args) {
        if (permission != null && !commandSender.hasPermission(permission)) {
            commandSender.sendMessage("beeswarm.command.nopermission");
            return false;
        }

        if (args.length == 0) {
            commandSender.sendMessage("beeswarm.command.playernotfound");
            return false;
        }

        val player = Bukkit.getPlayerExact(args[0]);
        if (player == null) {
            commandSender.sendMessage("beeswarm.command.playernotfound");
            return false;
        }

        User user = player.getBungeePlayer();

        try {
            return execute(user, s, args);
        } catch (Exception e) {
            e.printStackTrace();
            user.sendMessage("beeswarm.command.error");
            user.sendMessage("§c" + getUsage());
            return false;
        }
    }

}
