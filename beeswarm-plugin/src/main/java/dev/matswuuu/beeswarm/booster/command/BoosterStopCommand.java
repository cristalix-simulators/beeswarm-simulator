package dev.matswuuu.beeswarm.booster.command;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.booster.command.completer.BoosterNameCompleter;
import dev.matswuuu.beeswarm.booster.service.BoosterService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.NotArg;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

import java.util.UUID;

@SubCommand(
        parent = BoosterCommand.class,
        value = @Command(
                aliases = "stop",
                permissions = BoosterCommand.PERMISSION
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterStopCommand {

    BoosterService boosterService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(BoosterNameCompleter.class) String boosterName,
                        @DefaultValue UUID buyer) {
        var queueId = buyer == null ? boosterName : boosterName + "-" + buyer;
        boosterService.stopBooster(queueId).thenAccept(sender::sendMessage);
    }

}
