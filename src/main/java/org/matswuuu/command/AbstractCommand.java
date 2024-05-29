package org.matswuuu.command;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.injection.Manager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractCommand extends Command implements Manager {

    Map<UUID, Long> active = new HashMap<>();
    long cooldown;

    public AbstractCommand(String name, long cooldown, TimeUnit timeUnit, CommandHandler handler) {
        super(name);
        this.usageMessage = "/" + name + " ";
        this.cooldown = timeUnit.toMillis(cooldown);

        handler.register(this);
    }

    public AbstractCommand(String name, long cooldown, TimeUnit timeUnit,
                           CommandHandler handler, String permission) {
        this(name, cooldown, timeUnit, handler);
        this.permission = permission;
    }

    public AbstractCommand(String name, long cooldown, TimeUnit timeUnit,
                           CommandHandler handler, CommandPermission commandPermission) {
        this(name, cooldown, timeUnit, handler, commandPermission.getPermission());
    }

    abstract public boolean execute(CommandSender sender, String[] args);

    @Override
    public boolean execute(CommandSender commandSender, String s, String[] args) {
        if (permission != null && !commandSender.hasPermission(permission)) {
            val component = new TranslatableComponent("beeswarm.command.nopermission");
            commandSender.sendMessage(component);
            return false;
        }

        if (commandSender instanceof Player player) {
            val uuid = player.getUniqueId();
            val current = System.currentTimeMillis();

            if (active.containsKey(uuid) && !player.hasPermission(CommandPermission.ADMIN.getPermission())) {
                if (active.get(uuid) > current - cooldown) {
                    val component = new TranslatableComponent("beeswarm.command.cooldown");
                    player.sendMessage(component);
                    return false;
                }
            }

            active.put(uuid, current);
        }

        try {
            return execute(commandSender, args);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            e.printStackTrace();
            val component = new TranslatableComponent("beeswarm.command.error");
            commandSender.sendMessage(component);
            commandSender.sendMessage("§c" + getUsage());
            return false;
        }
    }

}
