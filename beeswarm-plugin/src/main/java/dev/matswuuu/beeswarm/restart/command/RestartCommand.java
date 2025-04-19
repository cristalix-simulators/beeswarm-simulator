package dev.matswuuu.beeswarm.restart.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "restart",
        permissions = RestartCommand.PERMISSION,
        executable = false
)
@Component
public class RestartCommand {

    public static final String PERMISSION = "beeswarm.admin.reason";

}
