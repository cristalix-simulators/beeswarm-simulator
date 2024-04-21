package org.matswuuu.commands;

import lombok.val;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Cmd;

@Cmd(name = "setpollen")
public class AddPollen implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] args) {
        if (!(commandSender instanceof Player player) || !commandSender.hasPermission("adm")) return false;

        User user = player.getBungeePlayer();
        val amount = Long.parseLong(args[0]);
        user.setPollen(amount);

        return true;
    }
}
