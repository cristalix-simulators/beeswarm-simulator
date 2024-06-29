package org.matswuuu.command.admin;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.annotation.CommandRequireValidPlayer;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import dev.matswuuu.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.plugin.AbstractSpringPlugin;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.List;

@Component
@ConfigurationProperties("command.other.op")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class OpCommand implements CommandListener {

    SchedulerService schedulerService;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(CommandSender sender,
                           @CommandRequireValidPlayer Player target) {
        var service = IPermissionService.get();
        service.getPermissionContext(target.getUniqueId()).thenAccept(context ->
                schedulerService.runTask(() -> context.setPermissions(List.of("*")))
        );

        sender.sendMessage("Successfully opped!");

        return true;
    }

}
