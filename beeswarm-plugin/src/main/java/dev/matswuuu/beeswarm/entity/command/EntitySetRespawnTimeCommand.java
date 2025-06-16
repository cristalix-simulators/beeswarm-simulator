package dev.matswuuu.beeswarm.entity.command;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = EntityCommand.class,
        value = @Command(
                aliases = "time",
                permissions = "beeswarm.admin"
        )
)
@Component
public class EntitySetRespawnTimeCommand {

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) User target,
                        String mobId,
                        @Range(min = 0) long time) {
        target.getMobs().stream()
                .filter(mob -> mob.getOriginalName().equalsIgnoreCase(mobId))
                .findFirst()
                .ifPresentOrElse(mob -> mob.setTimeCreated(time), () -> sender.sendMessage("no such mob"));
    }

}
