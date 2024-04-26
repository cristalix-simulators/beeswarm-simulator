package org.matswuuu.command.admin;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.matswuuu.command.AbstractUserCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.command.CommandPermission;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

import java.util.concurrent.TimeUnit;

@Manager
@Singleton
public class SetPollenCommand extends AbstractUserCommand {

    @Inject
    public SetPollenCommand(CommandHandler handler) {
        super("setpollen", 1, TimeUnit.SECONDS, handler, CommandPermission.ADMIN);
        this.usageMessage += "<amount>";
    }

    @Override
    public boolean execute(CommandSender sender, User target, String[] args) {
        val amount = args[1];
        target.setPollen(Long.parseLong(amount));

        return true;
    }

}
