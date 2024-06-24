package org.matswuuu.command;

import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.matswuuu.user.User;

import java.util.concurrent.TimeUnit;

public abstract class AbstractUserCommand extends AbstractCommand {

    public AbstractUserCommand(String name, long cooldown, TimeUnit timeUnit, CommandHandler handler) {
        super(name, cooldown, timeUnit, handler);
        this.usageMessage += "<player> ";
    }

    public AbstractUserCommand(String name, long cooldown, TimeUnit timeUnit,
                               CommandHandler handler, String permission) {
        this(name, cooldown, timeUnit, handler);
        this.permission = permission;
    }

    public AbstractUserCommand(String name, long cooldown, TimeUnit timeUnit,
                               CommandHandler handler, CommandPermission commandPermission) {
        this(name, cooldown, timeUnit, handler, commandPermission.getPermission());
    }

    public abstract boolean execute(CommandSender sender, User target, String[] args);

    @Override
    public boolean execute(CommandSender commandSender, String[] args) {
        if (args.length == 0) {
            val component = new TranslatableComponent("beeswarm.command.playernotfound");
            commandSender.sendMessage(component);
            return false;
        }


        Bukkit.getPluginManager().registerEvents();


        val player = Bukkit.getPlayerExact(args[0]);
        if (player == null) {
            val component = new TranslatableComponent("beeswarm.command.playernotfound");
            commandSender.sendMessage(component);
            return false;
        }

        User target = player.getBungeePlayer();
        return execute(commandSender, target, args);
    }

}
