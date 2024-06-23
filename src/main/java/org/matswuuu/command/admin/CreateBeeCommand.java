package org.matswuuu.command.admin;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.matswuuu.command.AbstractUserCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.command.CommandPermission;
import org.matswuuu.item.base.egg.EggService;
import org.matswuuu.user.User;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CreateBeeCommand extends AbstractUserCommand {

    EggService eggService;

    @Inject
    public CreateBeeCommand(CommandHandler handler, EggService eggService) {
        super("createbee", 1, TimeUnit.SECONDS, handler, CommandPermission.ADMIN);
        this.usageMessage += "<type> <slot> <bond>";
        this.eggService = eggService;
    }

    @Override
    public boolean execute(CommandSender sender, User target, String[] args) {
        val index = args.length >= 3 ? Integer.parseInt(args[2]) : (int) target.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();
        val bond = args.length >= 4 ? Long.parseLong(args[3]) : 0;

        if (index >= 50) throw new IllegalArgumentException("Bee index is out of range");

        eggService.hatch(args[1], target, index, bond);

        return true;
    }

}
