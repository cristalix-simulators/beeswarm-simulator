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
                aliases = "start",
                permissions = "beeswarm.phenomenon"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PhenomenonStartCommand {

    PhenomenonService phenomenonService;

    @CommandHandler
    public void execute(String phenomenon) {
        phenomenonService.start(phenomenon);
    }

}
