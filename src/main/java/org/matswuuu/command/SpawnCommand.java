package org.matswuuu.command;

import org.bukkit.command.CommandSender;

public class SpawnCommand extends AbstractCommand {

    @Override
    public boolean execute(CommandSender commandSender, String s, String[] strings) {


        if (isOnCooldown(user)) return false;

        return false;
    }

}
