package dev.matswuuu.beeswarm.phenomenon.command;

import dev.matswuuu.beeswarm.phenomenon.PhenomenonService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = PhenomenonCommand.class,
        value = @Command(
                aliases = "stop",
                permissions = "beeswarm.phenomenon"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PhenomenonStopCommand {

    PhenomenonService phenomenonService;

    @CommandHandler
    public void execute(String phenomenon) {
        phenomenonService.stop(phenomenon, true);
    }

}
