package org.matswuuu.command.admin;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.command.AbstractUserCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.command.CommandPermission;
import org.matswuuu.user.User;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OpCommand extends AbstractUserCommand {

    BeeSwarmPlugin beeSwarm;

    @Inject
    public OpCommand(CommandHandler handler, BeeSwarmPlugin beeSwarm) {
        super("op", 1, TimeUnit.SECONDS, handler, CommandPermission.ADMIN);
        this.beeSwarm = beeSwarm;
    }

    @Override
    public boolean execute(CommandSender sender, User target, String[] args) {
        val service = IPermissionService.get();
        service.getPermissionContext(target.getUuid()).thenAccept(context ->
            Bukkit.getScheduler().runTask(beeSwarm, () -> context.setPermissions(List.of("*")))
        );

        sender.sendMessage("+ op");

        return true;
    }

}
