package org.matswuuu.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
public class SetPollenCommand extends AbstractUserCommand {

    @Inject
    public SetPollenCommand(CommandHandler handler) {
        super("setpollen", handler, CommandPermission.ADMIN);
        this.usageMessage += "<amount>";
    }

    @Override
    boolean execute(User user, String s, String[] args) {
        val amount = args[1];
        user.setPollen(Long.parseLong(amount));

        return true;
    }

}
