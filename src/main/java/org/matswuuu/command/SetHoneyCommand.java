package org.matswuuu.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

import java.util.concurrent.TimeUnit;

@Manager
@Singleton
public class SetHoneyCommand extends AbstractUserCommand {

    @Inject
    public SetHoneyCommand(CommandHandler handler) {
        super("sethoney", 1, TimeUnit.SECONDS, handler, CommandPermission.ADMIN);
        this.usageMessage += "<amount>";
    }

    @Override
    boolean execute(User user, String s, String[] args) {
        val amount = args[1];
        user.setHoney(Long.parseLong(amount));

        return true;
    }

}
