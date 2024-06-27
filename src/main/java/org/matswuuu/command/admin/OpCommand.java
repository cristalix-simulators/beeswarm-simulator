package org.matswuuu.command.admin;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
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

    AbstractSpringPlugin plugin;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(CommandSender sender, Player target) {
        if (target == null) {
            sender.sendMessage(new TranslatableComponent("beeswarm.command.playeroffline"));
            return true;
        }

//        Bukkit.getPluginManager().addPermission(new Permission());
        target.setOp(!target.isOp());
//        var service = IPermissionService.get();
//        service.getPermissionContext(target.getUuid()).thenAccept(context ->
//                Bukkit.getScheduler().runTask(plugin, () -> context.setPermissions(List.of("*")))
//        );

        sender.sendMessage("+ op");
        return true;
    }

}
