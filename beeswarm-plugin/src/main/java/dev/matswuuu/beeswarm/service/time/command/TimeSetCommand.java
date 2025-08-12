package dev.matswuuu.beeswarm.service.time.command;

import dev.matswuuu.beeswarm.service.time.DayTimeService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@Command(
        aliases = "tset",
        permissions = "beeswarm.time"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TimeSetCommand {

    DayTimeService timeService;

    @CommandHandler
    public void execute(@Sender CommandSender sender, int time) {
        timeService.setTime(time);
    }

}
