package dev.matswuuu.beeswarm.entity.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "entity",
        permissions = "beeswarm.admin",
        executable = false
)
@Component
public class EntityCommand {

}
