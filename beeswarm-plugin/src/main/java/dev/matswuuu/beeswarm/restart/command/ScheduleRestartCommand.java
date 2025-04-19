package dev.matswuuu.beeswarm.restart.command;

import dev.matswuuu.beeswarm.restart.RestartService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;
import ru.cristalix.core.commands.AlertCommand;

import java.time.Duration;

@SubCommand(
        parent = RestartCommand.class,
        value = @Command(
                aliases = "schedule",
                permissions = RestartCommand.PERMISSION
        )
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ScheduleRestartCommand {

    RestartService restartService;

    @CommandHandler
    public void execute(@Sender CommandSender commandSender,
                        Duration time,
                        @DefaultValue String reason) {
        log.info("{} schedules reason with reason '{}' after '{}'",
                commandSender.getName(), reason, time.toString());
        restartService.scheduleRestart(reason, time);
    }

}
