package dev.matswuuu.beeswarm.booster.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "booster",
        executable = false,
        permissions = BoosterCommand.PERMISSION
)
@Component
public class BoosterCommand {

    public static final String PERMISSION = "beeswarm.admin.booster";

}
