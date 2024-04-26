package org.matswuuu.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;

import java.util.concurrent.TimeUnit;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CreateBeeCommand extends AbstractUserCommand {

    EggManager eggManager;

    @Inject
    public CreateBeeCommand(CommandHandler handler, EggManager eggManager) {
        super("createbee", 1, TimeUnit.SECONDS, handler, CommandPermission.ADMIN);
        this.usageMessage += "<type> <slot> <bond>";
        this.eggManager = eggManager;
    }

    @Override
    boolean execute(User user, String s, String[] args) {
        val index = args.length >= 2 ? Integer.parseInt(args[2]) : user.getBees().size() - 25;
        val bond = args.length >= 3 ? Long.parseLong(args[3]) : 0;

        eggManager.hatch(args[1], user, index, bond);

        return true;
    }

}
